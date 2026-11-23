package br.unijorge.urnacidada.contrato;

import java.util.List;

public interface CatalogoFacade {

    List<CandidatoDetalhe> listarCandidatos(String cargoId);

    CandidatoDetalhe consultarCandidato(String cargoId, String numero);
}