package br.hub.clima;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.util.function.Consumer;

/** Adapter for the exact Clima LG 1.1 ABI pinned by the build. The existing
 * ViewModel remains responsible for its DataStore, IR hardware and UI feedback. */
final class OriginalControl {
    private static void result(Activity activity,String text){
        if(!activity.isDestroyed()) Toast.makeText(activity,text,Toast.LENGTH_LONG).show();
    }
    private interface Operation { Object invoke(w1.c completion); }
    private static void suspend(Activity activity,Operation operation,Consumer<Object> success){
        Handler main=new Handler(Looper.getMainLooper());
        u1.d completion=new u1.d(){
            public u1.i w(){return u1.j.d;}
            public void d(Object value){
                main.post(()->{
                    if(value instanceof q1.i){Throwable cause=((q1.i)value).d;result(activity,cause.getMessage()==null?"Falha ao ajustar o controle.":cause.getMessage());}
                    else success.accept(value);
                });
            }
        };
        // The original store uses ContinuationImpl, including for synchronous completions.
        w1.c bridge=new w1.c(completion){public Object n(Object value){return value;}};
        Object immediate=operation.invoke(bridge);
        if(immediate!=v1.a.d)completion.d(immediate);
    }
    static void apply(Activity activity,AcVoice change){
        n1.N found=null;
        for(Object v:((b.k)activity).e().a.values())if(v instanceof n1.N){found=(n1.N)v;break;}
        if(found==null){result(activity,"O controle está carregando. Toque no microfone novamente.");return;}
        final n1.N model=found;
        if(Boolean.FALSE.equals(change.power)){
            suspend(activity,done->n1.N.d(model,done),ignored->{});return;
        }
        suspend(activity,done->model.c.t(previous->{
            k1.h old=(k1.h)previous;
            int t=change.temperature==null?old.c:change.temperature;
            if(change.delta!=null)t+=change.delta;
            if(t<18||t>30)throw new IllegalArgumentException("Escolha de 18 a 30 graus.");
            k1.a mode=change.mode==null?old.b:k1.a.valueOf(change.mode);
            if((change.temperature!=null||change.delta!=null)&&mode.name().equals("FAN"))mode=k1.a.valueOf("COOL");
            k1.k fan=change.fan==null?old.d:k1.k.valueOf(change.fan);
            boolean edit=change.temperature!=null||change.delta!=null||change.mode!=null||change.fan!=null;
            return new k1.h(old.a,mode,t,fan,old.e,edit?false:old.f,old.g);
        },done),updated->{
            k1.h state=(k1.h)updated;
            if(state.a)model.f(0L);
            else suspend(activity,done->n1.N.e(model,done),ignored->{});
        });
    }
}
