"""Build the voice extension against the verified LG 1.1 runtime."""
import argparse
import hashlib
import os
from pathlib import Path
import secrets
import shutil
import struct
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parent
BASE = ROOT / "base" / "Clima-LG-v1.1.apk"
EXPECTED = "3688d7999a62f26a6f7663da9223847f810de2a260de6980547132cd36be43f3"

def run(*args):
    subprocess.run([str(a) for a in args], check=True)

def rename_table(data, package):
    table = bytearray(data)
    offset = struct.unpack_from("<H",table,2)[0]
    changed = 0
    while offset < len(table):
        kind,header,size = struct.unpack_from("<HHI",table,offset)
        if size<header or not size: raise ValueError("Invalid Android resource chunk")
        if kind==0x200:
            field=slice(offset+12,offset+268)
            if table[field].decode("utf-16le").rstrip("\0")!="dev.clima.lgac": raise ValueError("Unexpected namespace")
            table[field]=package.encode("utf-16le").ljust(256,b"\0"); changed+=1
        offset+=size
    if changed!=1: raise ValueError("Missing resource package")
    return table

def build(sdk, jdk, output, manifest=None, extra=None):
    if hashlib.sha256(BASE.read_bytes()).hexdigest()!=EXPECTED: raise ValueError("Base APK must be Clima LG v1.1")
    exe=".exe" if os.name=="nt" else ""
    sdk=Path(sdk);jdk=Path(jdk)/"bin";bt=sdk/"build-tools/35.0.0";android=sdk/"platforms/android-35/android.jar"
    if not android.is_file(): raise ValueError("Install Android Platform 35 under ANDROID_HOME")
    java=jdk/("java"+exe)
    work=ROOT/"build";work.mkdir(exist_ok=True)
    output=Path(output).resolve(); output.parent.mkdir(exist_ok=True,parents=True)
    manifest=Path(manifest) if manifest else ROOT/"AndroidManifest.xml"
    package=ET.parse(manifest).getroot().get("package")
    with tempfile.TemporaryDirectory(dir=work) as temp:
        tmp=Path(temp)
        for name in ["stubs","classes","dex"]: (tmp/name).mkdir()
        stable=tmp/"ids.txt"
        stable.write_text(f"{package}:mipmap/ic_launcher = 0x7f080000\n{package}:style/Theme.Clima = 0x7f0a000a\n",encoding="utf-8")
        res=tmp/"res"
        shutil.copytree(ROOT/"res",res)
        if extra: shutil.copytree(Path(extra)/"res/drawable",res/"drawable",dirs_exist_ok=True)
        aapt=bt/("aapt2"+exe)
        run(aapt,"compile","--dir",res,"-o",tmp/"resources.zip")
        run(aapt,"link","--stable-ids",stable,"--manifest",manifest,"-I",android,"-o",tmp/"manifest.apk",tmp/"resources.zip")
        compiler=[jdk/("javac"+exe),"-encoding","UTF-8","-source","8","-target","8","-bootclasspath",str(bt/"core-lambda-stubs.jar")+os.pathsep+str(android)]
        run(*compiler,"-d",tmp/"stubs",*sorted((ROOT/"stubs").rglob("*.java")))
        src=list((ROOT/"java").rglob("*.java"))
        if extra:src+=list((Path(extra)/"java").rglob("*.java"))
        run(*compiler,"-classpath",tmp/"stubs","-d",tmp/"classes",*sorted(src))
        jar=jdk/("jar"+exe)
        run(jar,"cf",tmp/"extension.jar","-C",tmp/"classes",".")
        run(jar,"cf",tmp/"api.jar","-C",tmp/"stubs",".")
        run(java,"-cp",bt/"lib/d8.jar","com.android.tools.r8.D8","--min-api","26","--lib",android,"--classpath",tmp/"api.jar","--output",tmp/"dex",tmp/"extension.jar")
        with zipfile.ZipFile(BASE) as orig,zipfile.ZipFile(tmp/"manifest.apk") as resources,zipfile.ZipFile(tmp/"combined.apk","w") as dest:
            for entry in orig.infolist():
                name=entry.filename
                if name.startswith("META-INF/") and (name.endswith((".RSA",".SF",".EC",".DSA")) or name=="META-INF/MANIFEST.MF"):continue
                data=orig.read(entry)
                if name=="AndroidManifest.xml":data=resources.read(name)
                elif name=="resources.arsc":data=rename_table(data,package)
                elif extra and name in ("res/Qr.xml","res/0w.xml"):
                    icon="hubforeground" if name=="res/Qr.xml" else "hubbackground"
                    data=resources.read("res/drawable/"+icon+".xml")
                dest.writestr(name,data,compress_type=entry.compress_type)
            dest.write(tmp/"dex/classes.dex","classes2.dex",compress_type=zipfile.ZIP_DEFLATED)
            if extra:
                for asset in sorted((Path(extra)/"assets").iterdir()):
                    dest.write(asset,"assets/"+asset.name,compress_type=zipfile.ZIP_DEFLATED)
        align=bt/("zipalign"+exe)
        run(align,"-P","16","-f","4",tmp/"combined.apk",tmp/"aligned.apk")
        key=os.environ.get("CLIMA_KEYSTORE");pwd=os.environ.get("CLIMA_PASSFILE")
        if bool(key)!=bool(pwd):raise ValueError("Set both CLIMA_KEYSTORE and CLIMA_PASSFILE")
        if not key:
            signing=ROOT/".signing";signing.mkdir(exist_ok=True)
            key=signing/"local.p12";pwd=signing/"password"
            if not key.exists():
                pwd.write_text(secrets.token_urlsafe(32),encoding="ascii")
                run(jdk/("keytool"+exe),"-genkeypair","-keystore",key,"-storepass:file",pwd,"-alias","clima","-keyalg","RSA","-keysize","3072","-validity","9500","-dname","CN=Clima LG Local")
        signer=[java,"-jar",bt/"lib/apksigner.jar"]
        run(*signer,"sign","--ks",key,"--ks-pass","file:"+str(pwd),"--v4-signing-enabled","false","--out",tmp/"verified.apk",tmp/"aligned.apk")
        run(*signer,"verify","--verbose",tmp/"verified.apk")
        run(align,"-c","-P","16","4",tmp/"verified.apk")
        shutil.copyfile(tmp/"verified.apk",output)
    print(output)

if __name__=="__main__":
    cli=argparse.ArgumentParser()
    cli.add_argument("--sdk",default=os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT"),required=not(os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")))
    cli.add_argument("--jdk",default=os.getenv("JAVA_HOME"),required=not os.getenv("JAVA_HOME"))
    cli.add_argument("--out",default=ROOT/"build/Clima LG.apk")
    args=cli.parse_args()
    build(args.sdk,args.jdk,args.out)

