package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.ApuracaoFacade;
import br.unijorge.urnacidada.contrato.ContagemCandidato;
import br.unijorge.urnacidada.contrato.ContagemPartido;
import br.unijorge.urnacidada.contrato.ResultadoApuracao;
import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.Cargo;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.TipoEleicao;
import br.unijorge.urnacidada.dominio.TipoVoto;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import br.unijorge.urnacidada.dominio.Voto;
import br.unijorge.urnacidada.repositorio.CandidatoRepository;
import br.unijorge.urnacidada.repositorio.PartidoRepository;
import br.unijorge.urnacidada.repositorio.VotoRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApuracaoService implements ApuracaoFacade {

    private final VotoRepository votoRepository;
    private final CandidatoRepository candidatoRepository;
    private final PartidoRepository partidoRepository;
    private final Map<String, Cargo> cargosPorId;

    public ApuracaoService(VotoRepository votoRepository,
                           CandidatoRepository candidatoRepository,
                           PartidoRepository partidoRepository,
                           List<Cargo> cargos) {
        this.votoRepository = ValidadorDominio.exigirNaoNulo(votoRepository, "VotoRepository é obrigatório.");
        this.candidatoRepository = ValidadorDominio.exigirNaoNulo(candidatoRepository, "CandidatoRepository é obrigatório.");
        this.partidoRepository = ValidadorDominio.exigirNaoNulo(partidoRepository, "PartidoRepository é obrigatório.");
        List<Cargo> listaCargos = (cargos == null) ? List.of() : cargos;
        this.cargosPorId = listaCargos.stream()
                .collect(java.util.stream.Collectors.toMap(Cargo::getId, c -> c, (a, b) -> a));
    }

    @Override
    public ResultadoApuracao apurar(String sessaoId, String cargoId) {
        ValidadorDominio.exigirTexto(sessaoId, "A sessaoId é obrigatória para apuração.");
        ValidadorDominio.exigirTexto(cargoId, "O cargoId é obrigatório para apuração.");

        Cargo cargo = cargosPorId.get(cargoId);
        String nomeCargo = (cargo != null) ? cargo.getNome() : cargoId;
        boolean proporcional = (cargo != null) && (cargo.tipoEleicao() == TipoEleicao.PROPORCIONAL);

        List<Voto> votosCargo = votoRepository.listarPorSessao(sessaoId).stream()
                .filter(v -> v.getCargoId().equals(cargoId))
                .toList();

        long totalValidos = 0;
        long brancos = 0;
        long nulos = 0;

        Map<String, Long> votosPorCandidatoNumero = new LinkedHashMap<>();
        Map<String, Long> nominaisPorPartido = new LinkedHashMap<>();
        Map<String, Long> legendaPorPartido = new LinkedHashMap<>();

        for (Candidato cand : candidatoRepository.listarPorCargo(cargoId)) {
            votosPorCandidatoNumero.put(cand.getNumero(), 0L);
        }

        for (Voto voto : votosCargo) {
            TipoVoto tipo = voto.getTipo();
            if (tipo.contaComoValido()) {
                totalValidos++;
            }

            switch (tipo) {
                case BRANCO -> brancos++;
                case NULO -> nulos++;
                case LEGENDA -> {
                    if (proporcional && voto.getNumeroPartido() != null) {
                        legendaPorPartido.merge(voto.getNumeroPartido(), 1L, Long::sum);
                    }
                }
                case VALIDO -> {
                    String numCand = voto.getNumeroCandidato();
                    if (numCand != null) {
                        votosPorCandidatoNumero.merge(numCand, 1L, Long::sum);
                        if (proporcional) {
                            candidatoRepository.buscarPorNumero(cargoId, numCand)
                                    .ifPresent(c -> nominaisPorPartido.merge(c.getPartido().getNumero(), 1L, Long::sum));
                        }
                    }
                }
            }
        }

        List<ContagemCandidato> listaCandidatos = new ArrayList<>();
        for (Map.Entry<String, Long> entry : votosPorCandidatoNumero.entrySet()) {
            String numero = entry.getKey();
            long qtd = entry.getValue();
            Candidato cand = candidatoRepository.buscarPorNumero(cargoId, numero).orElse(null);
            String nomeCand = (cand != null) ? cand.getNome() : ("Candidato " + numero);
            String siglaPartido = (cand != null) ? cand.getPartido().getSigla() : "";
            listaCandidatos.add(new ContagemCandidato(numero, nomeCand, siglaPartido, qtd));
        }
        listaCandidatos.sort(Comparator.comparingLong(ContagemCandidato::votos).reversed());

        List<ContagemPartido> listaPartidos = new ArrayList<>();
        if (proporcional) {
            Map<String, Partido> partidosEncontrados = new LinkedHashMap<>();
            for (Partido p : partidoRepository.listarTodos()) {
                partidosEncontrados.put(p.getNumero(), p);
            }
            for (String numPartido : nominaisPorPartido.keySet()) {
                partidosEncontrados.computeIfAbsent(numPartido, k -> new Partido(k, k, "Partido " + k));
            }
            for (String numPartido : legendaPorPartido.keySet()) {
                partidosEncontrados.computeIfAbsent(numPartido, k -> new Partido(k, k, "Partido " + k));
            }

            for (Partido partido : partidosEncontrados.values()) {
                String num = partido.getNumero();
                long nominais = nominaisPorPartido.getOrDefault(num, 0L);
                long legenda = legendaPorPartido.getOrDefault(num, 0L);
                long soma = nominais + legenda;
                listaPartidos.add(new ContagemPartido(
                        num,
                        partido.getSigla(),
                        partido.getNome(),
                        nominais,
                        legenda,
                        soma
                ));
            }
            listaPartidos.sort(Comparator.comparingLong(ContagemPartido::totalVotos).reversed());
        }

        return new ResultadoApuracao(
                nomeCargo,
                totalValidos,
                brancos,
                nulos,
                listaCandidatos,
                listaPartidos
        );
    }
}