package br.unijorge.urnacidada.contrato;

public record ContagemCandidato(
        String numero,
        String nome,
        String siglaPartido,
        long votos
) {
}