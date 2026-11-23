package br.unijorge.urnacidada.contrato;

import java.util.List;

public record CandidatoDetalhe(
        String nome,
        String numero,
        String cargo,
        String nomePartido,
        String siglaPartido,
        String fotoCaminho,
        List<String> propostas
) {
    public CandidatoDetalhe {
        propostas = (propostas == null) ? List.of() : List.copyOf(propostas);
    }
}