package br.hub.clima;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.speech.RecognizerIntent;
import android.view.*;
import android.widget.*;

public final class VoiceButton extends Fragment {
    private FrameLayout frame;
    private View microphone;
    private HeaderAnchor anchor;
    private final PointF end=new PointF();
    private final ViewTreeObserver.OnPreDrawListener sync=()->{position();return true;};

    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    @Override public void onResume(){
        super.onResume();
        Activity activity=getActivity();
        activity.getWindow().getDecorView().post(()->{if(isResumed()&&!activity.isDestroyed()&&microphone==null)attach(activity);});
    }
    private void attach(Activity activity){
        frame=activity.findViewById(android.R.id.content);
        anchor=new HeaderAnchor();
        microphone=new View(activity){
            final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}
            @Override protected void onDraw(Canvas canvas){
                super.onDraw(canvas);
                float size=dp(20);
                canvas.save();canvas.translate((getWidth()-size)/2,(getHeight()-size)/2);canvas.scale(size/24,size/24);
                ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.8f);ink.setStrokeCap(Paint.Cap.ROUND);
                ink.setColor(0xffbcecff);
                canvas.drawRoundRect(9,2,15,14,3,3,ink);
                canvas.drawArc(5,4,19,18,0,180,false,ink);canvas.drawLine(12,18,12,21,ink);canvas.drawLine(9,21,15,21,ink);
                canvas.restore();
            }
        };
        GradientDrawable mask=new GradientDrawable();mask.setShape(GradientDrawable.OVAL);mask.setColor(0xffffffff);
        microphone.setBackground(new RippleDrawable(ColorStateList.valueOf(0x4078cfff),null,mask));
        microphone.setFocusable(true);microphone.setContentDescription("Comando de voz do ar-condicionado");
        microphone.setTooltipText("Comando de voz");
        microphone.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);listen();});
        microphone.setVisibility(View.INVISIBLE);
        frame.addView(microphone,new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.TOP|Gravity.LEFT));
        frame.getViewTreeObserver().addOnPreDrawListener(sync);
    }
    private void position(){
        if(!anchor.read(frame,end)){microphone.setVisibility(View.INVISIBLE);return;}
        float half=dp(44)/2f;
        // Keep the small glyph six dp from the lettering, inside a larger touch target.
        float x=end.x+dp(6)+dp(10)-half, y=end.y-half;
        microphone.setX(x);microphone.setY(y);microphone.setVisibility(View.VISIBLE);
    }
    private void listen(){
        Intent voice=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR");
        voice.putExtra(RecognizerIntent.EXTRA_PROMPT,"Por exemplo: coloque na temperatura 24 na velocidade média.");
        voice.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
        try{startActivityForResult(voice,SpeechInput.REQUEST);}
        catch(ActivityNotFoundException|SecurityException e){message("Ative um reconhecedor de voz em português no Android.");}
    }
    @Override public void onPause(){
        if(frame!=null){
            if(frame.getViewTreeObserver().isAlive())frame.getViewTreeObserver().removeOnPreDrawListener(sync);
            frame.removeView(microphone);
        }
        microphone=null;frame=null;anchor=null;super.onPause();
    }
    private void message(String text){if(isAdded())Toast.makeText(getActivity(),text,Toast.LENGTH_LONG).show();}
    @Override public void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=SpeechInput.REQUEST||!isAdded())return;
        String words=SpeechInput.result(result,data);
        if(words.isEmpty())return;
        try{OriginalControl.apply(getActivity(),AcVoice.parse(words));}
        catch(IllegalArgumentException e){message(e.getMessage());}
    }
}
