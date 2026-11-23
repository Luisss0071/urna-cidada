package br.unijorge.urnacidada.contrato;

import br.unijorge.urnacidada.dominio.TipoVoto;

import java.util.List;

public record EstadoUrna(
        List<String> nomesCargos,
        int indiceCargoAtual,
        int quantidadeDigitos,
        String digitos,
        SituacaoUrna situacao,
        TipoVoto tipoPrevisto,
        Aviso aviso,
        CandidatoDetalhe candidato,
        PartidoDetalhe partido,
        boolean confirmaHabilitado,
        boolean brancoHabilitado
) {
    public EstadoUrna {
        nomesCargos = (nomesCargos == null) ? List.of() : List.copyOf(nomesCargos);
        digitos = (digitos == null) ? "" : digitos;
        aviso = (aviso == null) ? Aviso.NENHUM : aviso;
    }
}