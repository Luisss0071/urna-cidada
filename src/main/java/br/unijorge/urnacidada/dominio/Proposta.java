package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public class Proposta {

    private final String titulo;
    private final String texto;

    public Proposta(String titulo, String texto) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título da proposta não pode ser vazio.");
        }
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto da proposta não pode ser vazio.");
        }
        this.titulo = titulo.trim();
        this.texto = texto.trim();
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