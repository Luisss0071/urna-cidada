package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.CandidatoDetalhe;
import br.unijorge.urnacidada.contrato.CatalogoFacade;
import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.Cargo;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Proposta;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import br.unijorge.urnacidada.repositorio.CandidatoRepository;
import br.unijorge.urnacidada.repositorio.PartidoRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CatalogoService implements CatalogoFacade {

    private final CandidatoRepository candidatoRepository;
    private final PartidoRepository partidoRepository;
    private final Map<String, Cargo> cargosPorId;

    public CatalogoService(CandidatoRepository candidatoRepository,
                           PartidoRepository partidoRepository,
                           List<Cargo> cargos) {
        this.candidatoRepository = ValidadorDominio.exigirNaoNulo(candidatoRepository, "CandidatoRepository é obrigatório.");
        this.partidoRepository = ValidadorDominio.exigirNaoNulo(partidoRepository, "PartidoRepository é obrigatório.");
        List<Cargo> listaCargos = (cargos == null) ? List.of() : cargos;
        this.cargosPorId = listaCargos.stream()
                .collect(Collectors.toMap(Cargo::getId, c -> c, (a, b) -> a));
    }

    @Override
    public List<CandidatoDetalhe> listarCandidatos(String cargoId) {
        if (cargoId == null || cargoId.isBlank()) {
            return List.of();
        }
        return candidatoRepository.listarPorCargo(cargoId).stream()
                .map(this::paraDetalhe)
                .toList();
    }

    @Override
    public CandidatoDetalhe consultarCandidato(String cargoId, String numero) {
        if (cargoId == null || cargoId.isBlank() || numero == null || numero.isBlank()) {
            return null;
        }
        return candidatoRepository.buscarPorNumero(cargoId, numero.trim())
                .map(this::paraDetalhe)
                .orElse(null);
    }

    private CandidatoDetalhe paraDetalhe(Candidato candidato) {
        Partido partido = partidoRepository.buscarPorNumero(candidato.getPartido().getNumero())
                .orElse(candidato.getPartido());

        Cargo cargo = cargosPorId.get(candidato.getCargoId());
        String nomeCargo = (cargo != null) ? cargo.getNome() : candidato.getCargoId();

        List<String> textosPropostas = candidato.getPropostas().stream()
                .map(Proposta::getTexto)
                .toList();

        return new CandidatoDetalhe(
                candidato.getNome(),
                candidato.getNumero(),
                nomeCargo,
                partido.getNome(),
                partido.getSigla(),
                candidato.getFotoCaminho(),
                textosPropostas
        );
    }
}