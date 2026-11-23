package br.unijorge.urnacidada.contrato;

import java.util.List;

public record ResultadoApuracao(
        String cargo,
        long totalValidos,
        long brancos,
        long nulos,
        List<ContagemCandidato> porCandidato,
        List<ContagemPartido> porPartido
) {
    public ResultadoApuracao {
        porCandidato = (porCandidato == null) ? List.of() : List.copyOf(porCandidato);
        porPartido = (porPartido == null) ? List.of() : List.copyOf(porPartido);
    }
}