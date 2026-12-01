package br.hub.clima;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** A single utterance is validated before any part of it reaches the remote. */
public final class AcVoice {
    public Integer temperature, delta;
    public String fan,mode;
    public Boolean power;
    private static final String[] DIGITS={"zero","um","dois","tres","quatro","cinco","seis","sete","oito","nove"};
    private static final Pattern NUMBER=Pattern.compile("-?\\d+");
    private static boolean has(String text,String regex){return Pattern.compile("\\b(?:"+regex+")\\b").matcher(text).find();}
    public static AcVoice parse(String input){
        String s=Normalizer.normalize(input.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}+","");
        if(has(s,"nao|exceto|talvez|amanha|timer|temporizador|minutos?|horas?|jet|turbo|swing|oscilacao"))
            throw new IllegalArgumentException("Use a voz para temperatura, velocidade, modo ou energia.");
        s=s.replaceAll("\\buma\\b","um").replaceAll("\\bduas\\b","dois");
        for(int i=1;i<10;i++)s=s.replaceAll("\\bvinte e "+DIGITS[i]+"\\b",String.valueOf(20+i));
        String[] teens={"dezesseis","dezessete","dezoito","dezenove","vinte"};
        for(int i=0;i<teens.length;i++)s=s.replaceAll("\\b"+teens[i]+"\\b",String.valueOf(16+i));
        s=s.replaceAll("\\btrinta\\b","30");
        for(int i=0;i<DIGITS.length;i++)s=s.replaceAll("\\b"+DIGITS[i]+"\\b",String.valueOf(i));
        if(s.matches(".*\\d[,.]\\d.*")||has(s,"meio|meia"))throw new IllegalArgumentException("Use graus inteiros.");
        AcVoice c=new AcVoice();Matcher numbers=NUMBER.matcher(s);
        if(numbers.find()){
            int n=Integer.parseInt(numbers.group());
            if(numbers.find())throw new IllegalArgumentException("Escolha uma temperatura por comando.");
            if(has(s,"aumente|aumentar|reduza|reduzir|diminua|diminuir")&&!has(s,"para|ate")){
                if(n<1||n>12)throw new IllegalArgumentException("Escolha uma variação de 1 a 12 graus.");
                c.delta=has(s,"aumente|aumentar")?n:-n;
            }else{
                if(n<18||n>30)throw new IllegalArgumentException("Escolha de 18 a 30 graus.");
                c.temperature=n;
            }
        }
        String[][] fans={{"LOW","baixa|fraca|minima|lenta"},{"MEDIUM","media|medio|moderada"},{"HIGH","alta|forte|maxima|rapida"},{"AUTO","(?:velocidade|ventilacao)\\s+automatica"}};
        for(String[] option:fans)if(has(s,option[1])){
            if(c.fan!=null)throw new IllegalArgumentException("Escolha uma velocidade por comando.");
            c.fan=option[0];
        }
        if(has(s,"velocidade")&&c.fan==null)throw new IllegalArgumentException("Escolha baixa, média, alta ou automática.");
        String[][] modes={{"COOL","refrigerar|resfriar|modo frio"},{"DRY","desumidificar|modo seco"},{"FAN","ventilar|modo ventilador"},{"AI","modo automatico|modo inteligente"}};
        for(String[] option:modes)if(has(s,option[1])){
            if(c.mode!=null)throw new IllegalArgumentException("Escolha um modo por comando.");
            c.mode=option[0];
        }
        boolean changes=c.temperature!=null||c.delta!=null||c.fan!=null||c.mode!=null;
        if(has(s,"desligar|desliga|desligue|desative")){
            if(changes||has(s,"ligue|ligar|liga"))throw new IllegalArgumentException("Diga apenas ligar ou desligar.");
            c.power=false;
        }else if(changes||has(s,"ligar|ligue|liga"))c.power=true;
        else throw new IllegalArgumentException("Experimente “24 graus na velocidade média”.");
        if("FAN".equals(c.mode)&&(c.temperature!=null||c.delta!=null))throw new IllegalArgumentException("O modo Ventilar tem temperatura fixa.");
        return c;
    }
}
