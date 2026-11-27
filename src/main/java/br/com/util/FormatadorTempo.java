package br.com.util;

public class FormatadorTempo {

    public static String formatar(double minutos) {

        long totalSegundos = Math.round(minutos * 60);

        long horas = totalSegundos / 3600;
        long minutosRestantes = (totalSegundos % 3600) / 60;
        long segundos = totalSegundos % 60;

        return String.format("%02dh %02dmin %02ds",
                horas, minutosRestantes, segundos);
    }
}