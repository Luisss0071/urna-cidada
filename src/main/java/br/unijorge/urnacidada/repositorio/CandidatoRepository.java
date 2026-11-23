package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Candidato;

import java.util.List;
import java.util.Optional;

public interface CandidatoRepository {

    Optional<Candidato> buscarPorNumero(String cargoId, String numero);

    List<Candidato> listarPorCargo(String cargoId);
}