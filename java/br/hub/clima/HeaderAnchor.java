package br.hub.clima;

import android.graphics.PointF;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import java.util.List;

/** Reads the title emitted by the pinned Clima 1.1 Compose runtime. */
final class HeaderAnchor {
    private static final String TITLE="LG Dual Inverter";
    private m0.u owner;
    private r0.n title;
    private u0.w paragraph;
    private float measuredWidth=-1, measuredHeight=-1;
    private final int[] hostLocation=new int[2], frameLocation=new int[2];

    private static m0.u findOwner(View view){
        if(view instanceof m0.u)return (m0.u)view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                m0.u child=findOwner(group.getChildAt(i));
                if(child!=null)return child;
            }
        }
        return null;
    }
    private static r0.n findTitle(r0.n node){
        Object text=node.k().d.get(r0.q.t);
        if(text instanceof List){
            for(Object span:(List<?>)text)if(TITLE.equals(String.valueOf(span)))return node;
        }
        for(r0.n child:node.o(false,false)){
            r0.n found=findTitle(child);
            if(found!=null)return found;
        }
        return null;
    }
    private static u0.w textLayout(r0.n node){
        t0.A result=m0.M.k(node.k());
        if(result==null || result.b.h.isEmpty())return null;
        // t0.A and t0.a differ only by case in the original DEX. Resolve the latter
        // at runtime so that the compile-only ABI also builds on Windows.
        try{
            t0.m info=result.b.h.get(0);
            Object paragraph=t0.m.class.getField("a").get(info);
            return (u0.w)paragraph.getClass().getField("d").get(paragraph);
        }catch(ReflectiveOperationException e){return null;}
    }
    boolean read(ViewGroup frame,PointF out){
        if(owner==null||!owner.isAttachedToWindow())owner=findOwner(frame);
        if(owner==null)return false;
        if(title==null||!title.a.p){
            title=findTitle(owner.getSemanticsOwner().a());
            measuredWidth=-1;
        }
        if(title==null||!title.a.p)return false;
        T.d rect=title.e(); // Visible node bounds in the Compose owner's coordinates.
        float width=rect.c-rect.a,height=rect.d-rect.b;
        if(width<=0||height<=0)return false;
        if(measuredWidth!=width||measuredHeight!=height){
            paragraph=textLayout(title);
            measuredWidth=width;measuredHeight=height;
        }
        float right=rect.c,centerY=(rect.b+rect.d)/2f;
        if(paragraph!=null){
            Layout text=paragraph.e;
            int line=text.getLineCount()-1;
            if(line>=0){
                right=rect.a+Math.min(width,text.getLineRight(line));
                float lineCenter=paragraph.g+(text.getLineTop(line)+text.getLineBottom(line))/2f;
                if(lineCenter>height)return false;
                centerY=rect.b+lineCenter;
            }
        }
        owner.getLocationInWindow(hostLocation);frame.getLocationInWindow(frameLocation);
        out.set(right+hostLocation[0]-frameLocation[0],centerY+hostLocation[1]-frameLocation[1]);
        return true;
    }
}
