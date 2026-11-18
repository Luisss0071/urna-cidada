package br.unijorge.urnacidada.dominio;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CandidatoTest {

    @Test
    void partido_deveNormalizarSiglaEManterDadosValidos() {
        Partido partido = new Partido("91", " pav ", "Partido da Área Verde");

        assertEquals("91", partido.getNumero());
        assertEquals("PAV", partido.getSigla());
        assertEquals("Partido da Área Verde", partido.getNome());
    }

    @Test
    void partido_comNumeroInvalido_deveLancarExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Partido("9", "PAV", "Partido Teste"));
        assertThrows(IllegalArgumentException.class,
                () -> new Partido("910", "PAV", "Partido Teste"));
        assertThrows(IllegalArgumentException.class,
                () -> new Partido("AB", "PAV", "Partido Teste"));
    }

    @Test
    void candidato_comNumeroDivergenteDoPartido_deveLancarExcecao() {
        Partido partido91 = new Partido("91", "PAV", "Partido da Área Verde");

        assertThrows(IllegalArgumentException.class,
                () -> new Candidato("9201", "Ana Silva", "DEPUTADO_FEDERAL", partido91, null, List.of()));
    }

    @Test
    void candidato_semPartido_deveLancarExcecao() {
        assertThrows(NullPointerException.class,
                () -> new Candidato("9101", "Ana Silva", "DEPUTADO_FEDERAL", null, null, List.of()));
    }

    @Test
    void candidato_listaDePropostas_deveSerImutavel() {
        Partido partido = new Partido("91", "PAV", "Partido da Área Verde");
        List<Proposta> listaOriginal = new ArrayList<>();
        listaOriginal.add(new Proposta("Educação Digital", "Laboratórios nas escolas públicas."));

        Candidato candidato = new Candidato("9101", "Ana Silva", "DEPUTADO_FEDERAL", partido, "9101.png", listaOriginal);

        // Alterar a lista externa não afeta o candidato (cópia defensiva)
        listaOriginal.clear();
        assertEquals(1, candidato.getPropostas().size());

        // Tentar modificar a lista retornada pelo getter é bloqueado
        assertThrows(UnsupportedOperationException.class,
                () -> candidato.getPropostas().add(new Proposta("Outra", "Texto")));
    }
}