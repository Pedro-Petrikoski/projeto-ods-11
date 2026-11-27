package br.com.util;

public class FormatadorCpf {

    public static String formatar(String cpf) {

        if (cpf == null) {
            return "";
        }

        String numeros = cpf.replaceAll("\\D", "");

        if (numeros.length() != 11) {
            return cpf;
        }

        return numeros.replaceFirst(
                "(\\d{3})(\\d{3})(\\d{3})(\\d{2})",
                "$1.$2.$3-$4");
    }
}