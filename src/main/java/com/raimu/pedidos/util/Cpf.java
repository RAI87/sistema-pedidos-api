package com.raimu.pedidos.util;

public final class Cpf {

    private Cpf() {
    }

    public static boolean valido(String valor) {
        if (valor == null) {
            return false;
        }
        String cpf = valor.replaceAll("\\D", "");
        if (cpf.length() != 11) {
            return false;
        }
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }
        for (int posicao = 9; posicao < 11; posicao++) {
            int soma = 0;
            for (int i = 0; i < posicao; i++) {
                soma += (cpf.charAt(i) - '0') * (posicao + 1 - i);
            }
            int digito = (soma * 10) % 11;
            if (digito == 10 || digito == 11) {
                digito = 0;
            }
            if (digito != cpf.charAt(posicao) - '0') {
                return false;
            }
        }
        return true;
    }
}
