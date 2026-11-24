package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.Aviso;
import br.unijorge.urnacidada.contrato.CandidatoDetalhe;
import br.unijorge.urnacidada.contrato.EstadoUrna;
import br.unijorge.urnacidada.contrato.PartidoDetalhe;
import br.unijorge.urnacidada.contrato.SituacaoUrna;
import br.unijorge.urnacidada.contrato.UrnaFacade;
import br.unijorge.urnacidada.dominio.TipoVoto;

import java.util.List;

public class UrnaFalsa implements UrnaFacade {

    private final StringBuilder digitos = new StringBuilder();
    private SituacaoUrna situacao = SituacaoUrna.DIGITANDO;
    private TipoVoto tipoPrevisto = null;
    private Aviso aviso = Aviso.NENHUM;

    @Override
    public void digitar(int digito) {
        if (situacao == SituacaoUrna.FINALIZADA || digito < 0 || digito > 9) {
            return;
        }
        if (digitos.length() < 4) {
            digitos.append(digito);
        }
        if (digitos.length() == 4) {
            situacao = SituacaoUrna.EM_CONFIRMACAO;
            tipoPrevisto = TipoVoto.VALIDO;
            aviso = Aviso.NENHUM;
        } else if (digitos.length() >= 2) {
            situacao = SituacaoUrna.EM_PREVIA;
            tipoPrevisto = TipoVoto.LEGENDA;
            aviso = Aviso.NENHUM;
        }
    }

    @Override
    public void corrigir() {
        digitos.setLength(0);
        situacao = SituacaoUrna.DIGITANDO;
        tipoPrevisto = null;
        aviso = Aviso.NENHUM;
    }

    @Override
    public void branco() {
        if (digitos.length() == 0 && situacao != SituacaoUrna.FINALIZADA) {
            situacao = SituacaoUrna.EM_CONFIRMACAO;
            tipoPrevisto = TipoVoto.BRANCO;
            aviso = Aviso.NENHUM;
        }
    }

    @Override
    public void confirmar() {
        if (situacao == SituacaoUrna.EM_PREVIA) {
            situacao = SituacaoUrna.EM_CONFIRMACAO;
        } else if (situacao == SituacaoUrna.EM_CONFIRMACAO) {
            situacao = SituacaoUrna.FINALIZADA;
        }
    }

    @Override
    public EstadoUrna estadoAtual() {
        PartidoDetalhe partido = new PartidoDetalhe("91", "PAV", "Partido Exemplo");
        CandidatoDetalhe candidato = (situacao == SituacaoUrna.EM_CONFIRMACAO && tipoPrevisto == TipoVoto.VALIDO)
                ? new CandidatoDetalhe("Candidato Exemplo", digitos.toString(), "Deputado Federal",
                partido.nome(), partido.sigla(), null, List.of("Proposta exemplo"))
                : null;

        return new EstadoUrna(
                List.of("Deputado Federal", "Presidente"),
                0,
                4,
                digitos.toString(),
                situacao,
                tipoPrevisto,
                aviso,
                candidato,
                tipoPrevisto != null ? partido : null,
                situacao == SituacaoUrna.EM_CONFIRMACAO || situacao == SituacaoUrna.EM_PREVIA,
                situacao == SituacaoUrna.DIGITANDO && digitos.length() == 0
        );
    }
}