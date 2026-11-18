package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public class Proposta {

    private final String titulo;
    private final String texto;

    public Proposta(String titulo, String texto) {
        this.titulo = ValidadorDominio.exigirTexto(titulo, "O título da proposta não pode ser vazio.");
        this.texto = ValidadorDominio.exigirTexto(texto, "O texto da proposta não pode ser vazio.");
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTexto() {
        return texto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Proposta proposta)) return false;
        return Objects.equals(titulo, proposta.titulo) && Objects.equals(texto, proposta.texto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo, texto);
    }
}