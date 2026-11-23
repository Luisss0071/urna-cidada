package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Partido;

import java.util.List;
import java.util.Optional;

public interface PartidoRepository {

    Optional<Partido> buscarPorNumero(String numero);

    List<Partido> listarTodos();
}