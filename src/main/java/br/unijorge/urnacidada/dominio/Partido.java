package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public class Partido {

    private final String numero;
    private final String sigla;
    private final String nome;

    public Partido(String numero, String sigla, String nome) {
        if (numero == null || !numero.matches("\\d{2}")) {
            throw new IllegalArgumentException("O número do partido deve conter exatamente 2 dígitos.");
        }
        if (sigla == null || sigla.isBlank()) {
            throw new IllegalArgumentException("A sigla do partido não pode ser vazia.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do partido não pode ser vazio.");
        }
        this.numero = numero;
        this.sigla = sigla.trim().toUpperCase();
        this.nome = nome.trim();
    }

    public String getNumero() {
        return numero;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Partido partido)) return false;
        return Objects.equals(numero, partido.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }
}