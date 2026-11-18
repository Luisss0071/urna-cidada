package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public final class ValidadorDominio {

    private ValidadorDominio() {
    }

    public static String exigirTexto(String valor, String mensagemErro) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagemErro);
        }
        return valor.trim();
    }

    public static String exigirPadrao(String valor, String regex, String mensagemErro) {
        if (valor == null || !valor.matches(regex)) {
            throw new IllegalArgumentException(mensagemErro);
        }
        return valor;
    }

    public static <T> T exigirNaoNulo(T objeto, String mensagemErro) {
        return Objects.requireNonNull(objeto, mensagemErro);
    }
}