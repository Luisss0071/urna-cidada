package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Voto;

import java.util.List;

public interface VotoRepository {

    void salvarTodos(List<Voto> votos);

    List<Voto> listarPorSessao(String sessaoId);
}
