package br.unijorge.urnacidada.contrato;

public record ContagemPartido(
        String numeroPartido,
        String sigla,
        String nome,
        long votosNominais,
        long votosLegenda,
        long totalVotos
) {
}