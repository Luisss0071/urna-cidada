package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public abstract class Cargo {

    private final String id;
    private final String nome;

    protected Cargo(String id, String nome) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O ID do cargo não pode ser vazio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do cargo não pode ser vazio.");
        }
        this.id = id;
        this.nome = nome;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public abstract int quantidadeDigitos();

    public abstract TipoEleicao tipoEleicao();

    public boolean permiteVotoLegenda() {
        return tipoEleicao() == TipoEleicao.PROPORCIONAL;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cargo cargo)) return false;
        return Objects.equals(id, cargo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
