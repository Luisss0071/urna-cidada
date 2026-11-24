package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.Aviso;
import br.unijorge.urnacidada.contrato.CandidatoDetalhe;
import br.unijorge.urnacidada.contrato.EstadoUrna;
import br.unijorge.urnacidada.contrato.PartidoDetalhe;
import br.unijorge.urnacidada.contrato.SituacaoUrna;
import br.unijorge.urnacidada.contrato.UrnaFacade;
import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.Cargo;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Proposta;
import br.unijorge.urnacidada.dominio.TipoVoto;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import br.unijorge.urnacidada.dominio.Voto;
import br.unijorge.urnacidada.repositorio.CandidatoRepository;
import br.unijorge.urnacidada.repositorio.PartidoRepository;
import br.unijorge.urnacidada.repositorio.VotoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Urna implements UrnaFacade {

    private final List<Cargo> cargos;
    private final String sessaoId;
    private final CandidatoRepository candidatoRepository;
    private final PartidoRepository partidoRepository;
    private final VotoRepository votoRepository;

    private final List<String> nomesCargos;
    private final List<Voto> votosPendentes = new ArrayList<>();

    private int indiceCargoAtual = 0;
    private StringBuilder digitos = new StringBuilder();
    private SituacaoUrna situacao = SituacaoUrna.DIGITANDO;
    private TipoVoto tipoPrevisto = null;
    private Aviso aviso = Aviso.NENHUM;
    private CandidatoDetalhe candidatoAtual = null;
    private PartidoDetalhe partidoAtual = null;

    public Urna(List<Cargo> cargos,
                String sessaoId,
                CandidatoRepository candidatoRepository,
                PartidoRepository partidoRepository,
                VotoRepository votoRepository) {
        if (cargos == null || cargos.isEmpty()) {
            throw new IllegalArgumentException("A urna precisa de pelo menos um cargo.");
        }
        for (Cargo c : cargos) {
            ValidadorDominio.exigirNaoNulo(c, "Cargo não pode ser nulo.");
        }
        this.cargos = List.copyOf(cargos);
        this.sessaoId = ValidadorDominio.exigirTexto(sessaoId, "A sessaoId é obrigatória.");
        this.candidatoRepository = ValidadorDominio.exigirNaoNulo(candidatoRepository, "CandidatoRepository é obrigatório.");
        this.partidoRepository = ValidadorDominio.exigirNaoNulo(partidoRepository, "PartidoRepository é obrigatório.");
        this.votoRepository = ValidadorDominio.exigirNaoNulo(votoRepository, "VotoRepository é obrigatório.");
        this.nomesCargos = this.cargos.stream().map(Cargo::getNome).toList();
    }

    @Override
    public void digitar(int digito) {
        if (digito < 0 || digito > 9) {
            return;
        }
        if (situacao != SituacaoUrna.DIGITANDO && situacao != SituacaoUrna.EM_PREVIA) {
            return;
        }

        Cargo cargo = cargoAtual();
        int limite = cargo.quantidadeDigitos();
        if (digitos.length() >= limite) {
            return;
        }

        digitos.append(digito);
        avaliarNumeroDigitado(cargo);
    }

    @Override
    public void corrigir() {
        if (situacao == SituacaoUrna.FINALIZADA) {
            return;
        }
        limparEntradaAtual();
    }

    @Override
    public void branco() {
        if (situacao == SituacaoUrna.FINALIZADA) {
            return;
        }
        if (digitos.length() > 0) {
            return;
        }
        limparEntradaAtual();
        situacao = SituacaoUrna.EM_CONFIRMACAO;
        tipoPrevisto = TipoVoto.BRANCO;
        aviso = Aviso.NENHUM;
    }

    @Override
    public void confirmar() {
        if (situacao == SituacaoUrna.FINALIZADA) {
            return;
        }

        Cargo cargo = cargoAtual();
        int limite = cargo.quantidadeDigitos();

        if (situacao == SituacaoUrna.EM_PREVIA) {
            if (digitos.length() >= 2 && digitos.length() < limite) {
                situacao = SituacaoUrna.EM_CONFIRMACAO;
            }
            return;
        }

        if (situacao != SituacaoUrna.EM_CONFIRMACAO) {
            return;
        }

        Voto votoRegistrado = construirVotoParaConfirmacao(cargo);
        if (votoRegistrado == null) {
            return;
        }

        votosPendentes.add(votoRegistrado);

        if (indiceCargoAtual + 1 < cargos.size()) {
            indiceCargoAtual++;
            limparEntradaAtual();
        } else {
            votoRepository.salvarTodos(List.copyOf(votosPendentes));
            votosPendentes.clear();
            digitos.setLength(0);
            candidatoAtual = null;
            partidoAtual = null;
            tipoPrevisto = null;
            aviso = Aviso.NENHUM;
            situacao = SituacaoUrna.FINALIZADA;
        }
    }

    @Override
    public EstadoUrna estadoAtual() {
        Cargo cargo = cargoAtual();
        boolean temDigitos = digitos.length() > 0;
        boolean podeConfirmar = (situacao == SituacaoUrna.EM_CONFIRMACAO)
                || (situacao == SituacaoUrna.EM_PREVIA && digitos.length() >= 2);
        boolean podeBranco = (situacao == SituacaoUrna.DIGITANDO) && !temDigitos;

        return new EstadoUrna(
                nomesCargos,
                indiceCargoAtual,
                cargo.quantidadeDigitos(),
                digitos.toString(),
                situacao,
                tipoPrevisto,
                aviso,
                candidatoAtual,
                partidoAtual,
                podeConfirmar,
                podeBranco
        );
    }

    private void avaliarNumeroDigitado(Cargo cargo) {
        String atual = digitos.toString();
        limparPreviaVisual();

        if (atual.length() == cargo.quantidadeDigitos()) {
            avaliarNumeroCompleto(cargo, atual);
            return;
        }

        if (cargo.permiteVotoLegenda() && atual.length() >= 2) {
            avaliarPreviaLegenda(atual);
        }
    }

    private void avaliarNumeroCompleto(Cargo cargo, String numero) {
        situacao = SituacaoUrna.EM_CONFIRMACAO;

        Optional<Candidato> candOpt = candidatoRepository.buscarPorNumero(cargo.getId(), numero);
        if (candOpt.isPresent()) {
            Candidato cand = candOpt.get();
            tipoPrevisto = TipoVoto.VALIDO;
            candidatoAtual = paraCandidatoDetalhe(cand, cargo);
            partidoAtual = paraPartidoDetalhe(cand.getPartido());
            return;
        }

        if (cargo.permiteVotoLegenda()) {
            Optional<Partido> partOpt = partidoRepository.buscarPorNumero(numero.substring(0, 2));
            if (partOpt.isPresent()) {
                tipoPrevisto = TipoVoto.LEGENDA;
                aviso = Aviso.CANDIDATO_INEXISTENTE;
                partidoAtual = paraPartidoDetalhe(partOpt.get());
                return;
            }
        }

        tipoPrevisto = TipoVoto.NULO;
        aviso = Aviso.NUMERO_ERRADO;
    }

    private void avaliarPreviaLegenda(String numero) {
        situacao = SituacaoUrna.EM_PREVIA;
        Optional<Partido> partOpt = partidoRepository.buscarPorNumero(numero.substring(0, 2));

        if (partOpt.isPresent()) {
            tipoPrevisto = TipoVoto.LEGENDA;
            partidoAtual = paraPartidoDetalhe(partOpt.get());
            return;
        }

        tipoPrevisto = TipoVoto.NULO;
        aviso = Aviso.NUMERO_ERRADO;
    }

    private void limparPreviaVisual() {
        situacao = SituacaoUrna.DIGITANDO;
        tipoPrevisto = null;
        aviso = Aviso.NENHUM;
        candidatoAtual = null;
        partidoAtual = null;
    }

    private Voto construirVotoParaConfirmacao(Cargo cargo) {
        if (tipoPrevisto == null) {
            return null;
        }
        String atual = digitos.toString();
        return switch (tipoPrevisto) {
            case VALIDO -> Voto.valido(cargo.getId(), sessaoId, atual);
            case LEGENDA -> {
                String numPartido = (partidoAtual != null)
                        ? partidoAtual.numero()
                        : atual.substring(0, Math.min(2, atual.length()));
                yield Voto.legenda(cargo.getId(), sessaoId, numPartido);
            }
            case BRANCO -> Voto.branco(cargo.getId(), sessaoId);
            case NULO -> Voto.nulo(cargo.getId(), sessaoId);
        };
    }

    private void limparEntradaAtual() {
        digitos.setLength(0);
        situacao = SituacaoUrna.DIGITANDO;
        tipoPrevisto = null;
        aviso = Aviso.NENHUM;
        candidatoAtual = null;
        partidoAtual = null;
    }

    private Cargo cargoAtual() {
        return cargos.get(indiceCargoAtual);
    }

    private PartidoDetalhe paraPartidoDetalhe(Partido partido) {
        return new PartidoDetalhe(partido.getNumero(), partido.getSigla(), partido.getNome());
    }

    private CandidatoDetalhe paraCandidatoDetalhe(Candidato cand, Cargo cargo) {
        List<String> propostas = cand.getPropostas().stream().map(Proposta::getTexto).toList();
        return new CandidatoDetalhe(
                cand.getNome(),
                cand.getNumero(),
                cargo.getNome(),
                cand.getPartido().getNome(),
                cand.getPartido().getSigla(),
                cand.getFotoCaminho(),
                propostas
        );
    }
}