# Clima LG com voz

Controle infravermelho de ar-condicionado LG para Android. Esta versão usa a tela 3D do Clima LG 1.1 e acrescenta um pequeno **ícone de microfone** ao lado do título **LG Dual Inverter**.

![Ilustração do ícone de microfone e do pedido de 24 graus com ventilação média](imagens/guia-de-voz.png)

[Baixar o APK na página de versões](https://github.com/Wawrzenieck/clima-lg/releases/latest)

## Instalação

1. Baixe **Clima-LG.apk** no seu celular Android e abra o arquivo.
2. Se solicitado, permita que o aplicativo usado para abrir o arquivo instale o APK.
3. Abra **Clima LG**. O controle pode ser instalado junto com o Hub Home.

## Como usar

Aponte a parte de cima do celular para a unidade interna. Toque no **microfone ao lado de LG Dual Inverter** e fale em português. A frase pode incluir vários ajustes.

- “Coloque na temperatura 24 na velocidade média.”
- “Modo refrigerar a vinte e três graus na velocidade alta.”
- “Reduza dois graus.”
- “Desligue o ar.”

O app interpreta a frase inteira antes de aplicar os ajustes. Aceita temperaturas de 18 a 30 °C. Um pedido de temperatura, modo ou velocidade também solicita que o ar ligue quando o controle está marcado como desligado. A unidade recebe o sinal por infravermelho. O visor indica a configuração selecionada no celular.

Os botões de oscilação, Jet, temporizador e compatibilidade continuam na interface original. O reconhecimento de voz é fornecido pelo serviço configurado no Android. A disponibilidade sem internet depende desse serviço.

Em **Compatibilidade**, use o perfil **LG2** para modelos Dual Inverter compatíveis. Se a unidade não responder, tente o **LG clássico** e use os botões de teste. O celular precisa ter emissor infravermelho. Para o desligamento agendado, deixe o celular apontado para o aparelho até o horário programado.

## Guias ilustrados

![Ajustes disponíveis no Clima LG: temperatura, ventilação, oscilação e temporizador](imagens/controles.png)

![Escolha do perfil infravermelho LG2 ou LG clássico e teste do sinal](imagens/compatibilidade.png)

## Conteúdo do projeto

| Pasta | Conteúdo |
| --- | --- |
| `base/` | APK Clima LG 1.1 fornecido como base. A interface 3D e o transmissor LG/LG2 estão compilados nesse arquivo. |
| `java/br/hub/clima/` | Código-fonte do microfone, interpretador de frases e integração com o estado usado pelos botões originais. |
| `stubs/` | Declarações das interfaces binárias usadas na compilação. A execução utiliza as implementações do APK base. |
| `tests/` | Casos de reconhecimento de intenção em português, incluindo frases ambíguas e fora dos limites. |

A integração verifica o SHA-256 do APK base. Para portar a outra versão, revise as interfaces em `stubs/` e o adaptador `OriginalControl.java`. Este repositório contém o código da extensão e o binário original. O código-fonte da interface 3D não acompanhava o APK.

## Compilar

Instale Python 3.9 ou superior, JDK 17, Android SDK Platform 35 e Android SDK Build Tools 35.0.0. Configure `ANDROID_HOME` e `JAVA_HOME` ou informe os diretórios no comando.

```sh
python build.py
```

O resultado é `build/Clima LG.apk`. O script compila a extensão em um segundo DEX, conserva os recursos visuais do original e verifica a assinatura e o alinhamento do APK. O pacote Android desta edição é `br.hub.clima`. Ele pode coexistir com a versão 1.1 e usa suas próprias preferências.

### Assinatura

Por padrão, a compilação gera uma chave local em `.signing/`, pasta privada ignorada pelo Git. Para assinar versões, defina `CLIMA_KEYSTORE` com o caminho do seu repositório de chaves e `CLIMA_PASSFILE` com o caminho do arquivo de senha. O repositório deve ter uma única chave de assinatura com a mesma senha do arquivo. Mantenha a mesma chave entre versões para permitir atualizações.

## Testar as frases

```sh
javac -encoding UTF-8 -d build/tests java/br/hub/clima/AcVoice.java tests/AcVoiceTest.java
java -cp build/tests br.hub.clima.AcVoiceTest
```

Para testar no aparelho, diga “24 graus na velocidade média”, confira as duas opções na tela e verifique a resposta da unidade. O telefone precisa ter emissor infravermelho e um serviço de reconhecimento de voz.
