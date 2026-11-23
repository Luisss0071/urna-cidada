package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.ValidadorDominio;
import br.unijorge.urnacidada.dominio.Voto;

import java.util.ArrayList;
import java.util.List;

public class MemoriaVotoRepository implements VotoRepository {

    private final List<Voto> votos = new ArrayList<>();

    @Override
    public void salvarTodos(List<Voto> novosVotos) {
        if (novosVotos == null || novosVotos.isEmpty()) {
            return;
        }
        for (Voto voto : novosVotos) {
            ValidadorDominio.exigirNaoNulo(voto, "Voto não pode ser nulo.");
        }
        votos.addAll(novosVotos);
    }

    @Override
    public List<Voto> listarPorSessao(String sessaoId) {
        if (sessaoId == null || sessaoId.isBlank()) {
            return List.of();
        }
        List<Voto> filtrados = new ArrayList<>();
        for (Voto voto : votos) {
            if (voto.getSessaoId().equals(sessaoId)) {
                filtrados.add(voto);
            }
        }
        return List.copyOf(filtrados);
    }
}