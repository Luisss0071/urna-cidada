package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.Aviso;
import br.unijorge.urnacidada.contrato.EstadoUrna;
import br.unijorge.urnacidada.contrato.SituacaoUrna;
import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.DeputadoFederal;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Presidente;
import br.unijorge.urnacidada.dominio.Proposta;
import br.unijorge.urnacidada.dominio.TipoVoto;
import br.unijorge.urnacidada.dominio.Voto;
import br.unijorge.urnacidada.repositorio.MemoriaCandidatoRepository;
import br.unijorge.urnacidada.repositorio.MemoriaPartidoRepository;
import br.unijorge.urnacidada.repositorio.MemoriaVotoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UrnaTest {

    private MemoriaVotoRepository votoRepository;
    private Urna urna;

    @BeforeEach
    void configurarCenario() {
        Partido p91 = new Partido("91", "PAV", "Partido da Área Verde");
        Partido p94 = new Partido("94", "PIN", "Partido da Inovação");

        Candidato dep9101 = new Candidato(
                "9101", "Ana Silva", "DEPUTADO_FEDERAL", p91, null,
                List.of(new Proposta("Educação", "Mais laboratórios."))
        );
        Candidato pres91 = new Candidato(
                "91", "Carlos Souza", "PRESIDENTE", p91, null,
                List.of(new Proposta("Saúde", "Atendimento digital."))
        );

        votoRepository = new MemoriaVotoRepository();
        urna = new Urna(
                List.of(new DeputadoFederal(), new Presidente()),
                "SESSAO_TESTE",
                new MemoriaCandidatoRepository(List.of(dep9101, pres91)),
                new MemoriaPartidoRepository(List.of(p91, p94)),
                votoRepository
        );
    }

    @Test
    void fluxoCompletoValido_deveSalvarTodosOsVotosApenasAoFinalizarUltimoCargo() {
        // 1º cargo: Deputado Federal (9101)
        urna.digitar(9);
        urna.digitar(1);
        assertEquals(SituacaoUrna.EM_PREVIA, urna.estadoAtual().situacao());
        assertEquals(TipoVoto.LEGENDA, urna.estadoAtual().tipoPrevisto());

        urna.digitar(0);
        urna.digitar(1);
        EstadoUrna previaDep = urna.estadoAtual();
        assertEquals(SituacaoUrna.EM_CONFIRMACAO, previaDep.situacao());
        assertEquals(TipoVoto.VALIDO, previaDep.tipoPrevisto());
        assertEquals("Ana Silva", previaDep.candidato().nome());

        urna.confirmar();

        // Ainda não salvou no banco porque falta Presidente
        assertTrue(votoRepository.listarPorSessao("SESSAO_TESTE").isEmpty());
        assertEquals(1, urna.estadoAtual().indiceCargoAtual());

        // 2º cargo: Presidente (91)
        urna.digitar(9);
        urna.digitar(1);
        urna.confirmar();

        assertEquals(SituacaoUrna.FINALIZADA, urna.estadoAtual().situacao());
        List<Voto> salvos = votoRepository.listarPorSessao("SESSAO_TESTE");
        assertEquals(2, salvos.size());
        assertEquals(TipoVoto.VALIDO, salvos.get(0).getTipo());
        assertEquals("9101", salvos.get(0).getNumeroCandidato());
        assertEquals(TipoVoto.VALIDO, salvos.get(1).getTipo());
        assertEquals("91", salvos.get(1).getNumeroCandidato());
    }

    @Test
    void deputadoComDoisDigitosDePartidoValido_devePermitirConfirmarVotoDeLegenda() {
        urna.digitar(9);
        urna.digitar(4);

        EstadoUrna estado = urna.estadoAtual();
        assertEquals(SituacaoUrna.EM_PREVIA, estado.situacao());
        assertEquals(TipoVoto.LEGENDA, estado.tipoPrevisto());
        assertTrue(estado.confirmaHabilitado());

        // Primeiro confirmar na prévia leva à tela de confirmação da legenda
        urna.confirmar();
        assertEquals(SituacaoUrna.EM_CONFIRMACAO, urna.estadoAtual().situacao());

        // Segundo confirmar efetiva o voto de legenda e avança para Presidente
        urna.confirmar();
        assertEquals(1, urna.estadoAtual().indiceCargoAtual());

        // Finaliza Presidente em branco para persistir a sessão
        urna.branco();
        urna.confirmar();

        List<Voto> salvos = votoRepository.listarPorSessao("SESSAO_TESTE");
        assertEquals(TipoVoto.LEGENDA, salvos.get(0).getTipo());
        assertEquals("94", salvos.get(0).getNumeroPartido());
        assertEquals(TipoVoto.BRANCO, salvos.get(1).getTipo());
    }

    @Test
    void deputadoComPartidoValidoECandidatoInexistente_deveVirarLegendaComAviso() {
        urna.digitar(9);
        urna.digitar(4);
        urna.digitar(0);
        urna.digitar(1);

        EstadoUrna estado = urna.estadoAtual();
        assertEquals(SituacaoUrna.EM_CONFIRMACAO, estado.situacao());
        assertEquals(TipoVoto.LEGENDA, estado.tipoPrevisto());
        assertEquals(Aviso.CANDIDATO_INEXISTENTE, estado.aviso());
        assertEquals("PIN", estado.partido().sigla());
    }

    @Test
    void numeroDePartidoInexistente_deveExibirNumeroErradoERegistrarNulo() {
        urna.digitar(5);
        urna.digitar(5);
        urna.digitar(5);
        urna.digitar(5);

        EstadoUrna estado = urna.estadoAtual();
        assertEquals(SituacaoUrna.EM_CONFIRMACAO, estado.situacao());
        assertEquals(TipoVoto.NULO, estado.tipoPrevisto());
        assertEquals(Aviso.NUMERO_ERRADO, estado.aviso());
    }

    @Test
    void corrigir_deveLimparDigitosEVoltarParaDigitando() {
        urna.digitar(9);
        urna.digitar(1);
        urna.corrigir();

        EstadoUrna estado = urna.estadoAtual();
        assertEquals(SituacaoUrna.DIGITANDO, estado.situacao());
        assertEquals("", estado.digitos());
        assertNull(estado.tipoPrevisto());
        assertTrue(estado.brancoHabilitado());
    }
}