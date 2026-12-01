package br.hub.clima;

import android.app.*;
import android.os.Bundle;

public final class VoiceApplication extends Application implements Application.ActivityLifecycleCallbacks {
    @Override public void onCreate(){super.onCreate();registerActivityLifecycleCallbacks(this);}
    @Override public void onActivityResumed(Activity activity){
        if(!activity.getClass().getName().equals("dev.clima.lgac.MainActivity"))return;
        activity.getWindow().getDecorView().post(()->{
            if(activity.isFinishing()||activity.isDestroyed())return;
            FragmentManager fm=activity.getFragmentManager();
            if(fm.isStateSaved())return;
            if(fm.findFragmentByTag("clima.voice")==null)
                fm.beginTransaction().add(new VoiceButton(),"clima.voice").commitNow();
        });
    }
    public void onActivityCreated(Activity a,Bundle b){} public void onActivityStarted(Activity a){}
    public void onActivityPaused(Activity a){} public void onActivityStopped(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){} public void onActivityDestroyed(Activity a){}
}
