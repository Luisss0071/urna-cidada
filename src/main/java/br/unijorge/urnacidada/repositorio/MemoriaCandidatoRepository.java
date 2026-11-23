package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.ValidadorDominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MemoriaCandidatoRepository implements CandidatoRepository {

    private final Map<String, Candidato> candidatosPorChave = new LinkedHashMap<>();

    public MemoriaCandidatoRepository(List<Candidato> candidatos) {
        if (candidatos != null) {
            for (Candidato candidato : candidatos) {
                ValidadorDominio.exigirNaoNulo(candidato, "Candidato não pode ser nulo.");
                candidatosPorChave.put(chave(candidato.getCargoId(), candidato.getNumero()), candidato);
            }
        }
    }

    @Override
    public Optional<Candidato> buscarPorNumero(String cargoId, String numero) {
        if (cargoId == null || numero == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(candidatosPorChave.get(chave(cargoId, numero)));
    }

    @Override
    public List<Candidato> listarPorCargo(String cargoId) {
        if (cargoId == null) {
            return List.of();
        }
        List<Candidato> resultado = new ArrayList<>();
        for (Candidato candidato : candidatosPorChave.values()) {
            if (candidato.getCargoId().equals(cargoId)) {
                resultado.add(candidato);
            }
        }
        return List.copyOf(resultado);
    }

    private String chave(String cargoId, String numero) {
        return cargoId + "::" + numero;
    }
}