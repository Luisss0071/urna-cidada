package br.unijorge.urnacidada.dominio;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Candidato {

    private final String numero;
    private final String nome;
    private final String cargoId;
    private final Partido partido;
    private final String fotoCaminho;
    private final List<Proposta> propostas;

    public Candidato(String numero,
                     String nome,
                     String cargoId,
                     Partido partido,
                     String fotoCaminho,
                     List<Proposta> propostas) {
        this.numero = ValidadorDominio.exigirPadrao(numero, "\\d+", "O número do candidato deve conter apenas dígitos.");
        this.nome = ValidadorDominio.exigirTexto(nome, "O nome do candidato não pode ser vazio.");
        this.cargoId = ValidadorDominio.exigirTexto(cargoId, "O cargoId do candidato não pode ser vazio.");
        this.partido = ValidadorDominio.exigirNaoNulo(partido, "O candidato deve estar vinculado a um partido.");

        if (!this.numero.startsWith(this.partido.getNumero())) {
            throw new IllegalArgumentException(
                    "O número do candidato (" + this.numero + ") deve começar com o número do partido (" + this.partido.getNumero() + ")."
            );
        }

        this.fotoCaminho = fotoCaminho;
        this.propostas = (propostas == null) ? Collections.emptyList() : List.copyOf(propostas);
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public String getCargoId() {
        return cargoId;
    }

    public Partido getPartido() {
        return partido;
    }

    public String getFotoCaminho() {
        return fotoCaminho;
    }

    public List<Proposta> getPropostas() {
        return propostas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Candidato that)) return false;
        return Objects.equals(numero, that.numero) && Objects.equals(cargoId, that.cargoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero, cargoId);
    }
}