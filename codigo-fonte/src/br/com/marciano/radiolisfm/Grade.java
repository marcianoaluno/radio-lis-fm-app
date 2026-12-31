package br.com.marciano.radiolisfm;
import java.util.Calendar;
public class Grade {
    static final String[][] SEMANA = {
        {"06:00","Manhã Total"},{"08:00","Show da Manhã"},{"10:00","Toca Tudo"},{"12:00","Alô Toca Aí"},
        {"14:00","Show da Tarde"},{"16:00","Pagodaço"},{"18:00","Arena Sertaneja"},{"20:00","As 15 Mais"},{"22:00","Love Music"}};
    static final String[][] SABADO = {
        {"06:00","Manhã Total"},{"08:00","Show da Manhã"},{"10:00","Toca Tudo"},{"12:00","Sábado VIP"},
        {"14:00","Show da Tarde"},{"16:00","Pagohits"},{"18:00","As 30 Mais"},{"20:00","Top 10"},{"22:00","Love Songs"}};
    static final String[][] DOMINGO = {
        {"06:00","Estação do Forró"},{"08:00","Domingão Total"},{"10:00","A Vez do Brasil"},{"12:00","Caldeirão Musical"},
        {"14:00","Forró da Melhor"},{"16:00","Bandas e Cia"},{"18:00","Melhor da Semana"},{"20:00","Falando de Amor"},{"22:00","Love Music"}};
    static String[][] doDia(int diaSemana){
        if(diaSemana==Calendar.SATURDAY) return SABADO;
        if(diaSemana==Calendar.SUNDAY) return DOMINGO;
        return SEMANA;
    }
    public static String programaAtual(){
        Calendar c=Calendar.getInstance();
        int h=c.get(Calendar.HOUR_OF_DAY);
        String[][] g=doDia(c.get(Calendar.DAY_OF_WEEK));
        String atual="Madrugada Lis FM, só música boa";
        for(String[] p:g){ int ph=Integer.parseInt(p[0].substring(0,2)); if(h>=ph) atual=p[1]; }
        if(h<6) atual="Madrugada Lis FM, só música boa";
        return atual;
    }
    public static String gradeCompleta(){
        StringBuilder sb=new StringBuilder();
        sb.append("Segunda a sexta:\n"); for(String[] p:SEMANA) sb.append(p[0]).append(" ").append(p[1]).append("\n");
        sb.append("\nSábado:\n"); for(String[] p:SABADO) sb.append(p[0]).append(" ").append(p[1]).append("\n");
        sb.append("\nDomingo:\n"); for(String[] p:DOMINGO) sb.append(p[0]).append(" ").append(p[1]).append("\n");
        sb.append("\nDe meia-noite às 6 da manhã, Madrugada Lis FM.");
        return sb.toString();
    }
}
