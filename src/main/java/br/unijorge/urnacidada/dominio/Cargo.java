package br.unijorge.urnacidada.dominio;

import java.util.Objects;

public abstract class Cargo {

    private final String id;
    private final String nome;

    protected Cargo(String id, String nome) {
        this.id = ValidadorDominio.exigirTexto(id, "O ID do cargo não pode ser vazio.");
        this.nome = ValidadorDominio.exigirTexto(nome, "O nome do cargo não pode ser vazio.");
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
