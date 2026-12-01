package br.hub.clima;

public final class AcVoiceTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static void reject(String words){
        try{AcVoice.parse(words);}catch(IllegalArgumentException expected){return;}
        throw new AssertionError("Should reject: "+words);
    }
    public static void main(String[] args){
        for(String phrase:new String[]{"coloque na temperatura 24 na velocidade média","vinte e quatro graus na velocidade média","ajuste a temperatura para 24 graus e a ventilação para médio"}){
            AcVoice cmd=AcVoice.parse(phrase);
            check(cmd.temperature==24&&cmd.fan.equals("MEDIUM")&&cmd.power,phrase);
        }
        check(AcVoice.parse("vinte e três graus").temperature==23,"23");
        check(AcVoice.parse("modo refrigerar na velocidade alta").mode.equals("COOL"),"mode");
        check(AcVoice.parse("velocidade automática").fan.equals("AUTO"),"automatic fan");
        check(!AcVoice.parse("desligue o ar").power,"off");
        check(AcVoice.parse("reduza dois graus").delta==-2,"relative");
        for(String phrase:new String[]{"não ligue","coloque entre 23 e 25","desligue em 20 minutos","16 graus","24,5 graus","velocidade média ou alta","modo ventilar a 24 graus","olá"})reject(phrase);
        System.out.println("16 casos de comandos de voz aprovados.");
    }
}
