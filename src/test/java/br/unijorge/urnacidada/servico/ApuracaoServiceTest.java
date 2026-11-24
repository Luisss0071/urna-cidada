package br.unijorge.urnacidada.servico;

import br.unijorge.urnacidada.contrato.ResultadoApuracao;
import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.DeputadoFederal;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Presidente;
import br.unijorge.urnacidada.dominio.Voto;
import br.unijorge.urnacidada.repositorio.MemoriaCandidatoRepository;
import br.unijorge.urnacidada.repositorio.MemoriaPartidoRepository;
import br.unijorge.urnacidada.repositorio.MemoriaVotoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApuracaoServiceTest {

    @Test
    void apurarDeputadoFederal_deveSomarVotosNominaisELegendaPorPartido() {
        Partido p91 = new Partido("91", "PAV", "Partido da Área Verde");
        Partido p92 = new Partido("92", "PSB", "Partido Social Brasileiro");

        Candidato dep9101 = new Candidato("9101", "Ana Silva", "DEPUTADO_FEDERAL", p91, null, List.of());
        Candidato dep9102 = new Candidato("9102", "Bruno Lima", "DEPUTADO_FEDERAL", p91, null, List.of());
        Candidato dep9203 = new Candidato("9203", "Carla Dias", "DEPUTADO_FEDERAL", p92, null, List.of());

        MemoriaVotoRepository votoRepo = new MemoriaVotoRepository();
        votoRepo.salvarTodos(List.of(
                Voto.valido("DEPUTADO_FEDERAL", "S1", "9101"),
                Voto.valido("DEPUTADO_FEDERAL", "S1", "9101"),
                Voto.valido("DEPUTADO_FEDERAL", "S1", "9102"),
                Voto.legenda("DEPUTADO_FEDERAL", "S1", "91"),
                Voto.valido("DEPUTADO_FEDERAL", "S1", "9203"),
                Voto.branco("DEPUTADO_FEDERAL", "S1"),
                Voto.nulo("DEPUTADO_FEDERAL", "S1")
        ));

        ApuracaoService service = new ApuracaoService(
                votoRepo,
                new MemoriaCandidatoRepository(List.of(dep9101, dep9102, dep9203)),
                new MemoriaPartidoRepository(List.of(p91, p92)),
                List.of(new DeputadoFederal(), new Presidente())
        );

        ResultadoApuracao resultado = service.apurar("S1", "DEPUTADO_FEDERAL");

        assertEquals("Deputado Federal", resultado.cargo());
        assertEquals(5, resultado.totalValidos());
        assertEquals(1, resultado.brancos());
        assertEquals(1, resultado.nulos());

        // Ranking de candidatos
        assertEquals("9101", resultado.porCandidato().get(0).numero());
        assertEquals(2, resultado.porCandidato().get(0).votos());

        // Ranking de partidos (PAV: 3 nominais + 1 legenda = 4)
        assertEquals("91", resultado.porPartido().get(0).numeroPartido());
        assertEquals(3, resultado.porPartido().get(0).votosNominais());
        assertEquals(1, resultado.porPartido().get(0).votosLegenda());
        assertEquals(4, resultado.porPartido().get(0).totalVotos());
    }
}