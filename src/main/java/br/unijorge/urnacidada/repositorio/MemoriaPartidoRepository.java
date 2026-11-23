package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.ValidadorDominio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MemoriaPartidoRepository implements PartidoRepository {

    private final Map<String, Partido> partidosPorNumero = new LinkedHashMap<>();

    public MemoriaPartidoRepository(List<Partido> partidos) {
        if (partidos != null) {
            for (Partido partido : partidos) {
                ValidadorDominio.exigirNaoNulo(partido, "Partido não pode ser nulo.");
                partidosPorNumero.put(partido.getNumero(), partido);
            }
        }
    }

    @Override
    public Optional<Partido> buscarPorNumero(String numero) {
        if (numero == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(partidosPorNumero.get(numero));
    }

    @Override
    public List<Partido> listarTodos() {
        return List.copyOf(partidosPorNumero.values());
    }
}