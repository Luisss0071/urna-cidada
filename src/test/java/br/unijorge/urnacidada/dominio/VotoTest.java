package br.unijorge.urnacidada.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VotoTest {

    @Test
    void votoValido_devePreencherApenasNumeroCandidatoEContarComoValido() {
        Voto voto = Voto.valido("PRESIDENTE", "TURMA_2A", "91");

        assertEquals(TipoVoto.VALIDO, voto.getTipo());
        assertTrue(voto.getTipo().contaComoValido());
        assertEquals("91", voto.getNumeroCandidato());
        assertNull(voto.getNumeroPartido());
        assertNotNull(voto.getMomento());
    }

    @Test
    void votoLegenda_devePreencherApenasNumeroPartidoEContarComoValido() {
        Voto voto = Voto.legenda("DEPUTADO_FEDERAL", "TURMA_2A", "91");

        assertEquals(TipoVoto.LEGENDA, voto.getTipo());
        assertTrue(voto.getTipo().contaComoValido());
        assertNull(voto.getNumeroCandidato());
        assertEquals("91", voto.getNumeroPartido());
    }

    @Test
    void votoBrancoENulo_naoDevemConterNumerosNemContarComoValidos() {
        Voto branco = Voto.branco("PRESIDENTE", "TURMA_2A");
        Voto nulo = Voto.nulo("DEPUTADO_FEDERAL", "TURMA_2A");

        assertFalse(branco.getTipo().contaComoValido());
        assertNull(branco.getNumeroCandidato());
        assertNull(branco.getNumeroPartido());

        assertFalse(nulo.getTipo().contaComoValido());
        assertNull(nulo.getNumeroCandidato());
        assertNull(nulo.getNumeroPartido());
    }

    @Test
    void votoValido_semNumeroCandidato_deveLancarExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> Voto.valido("PRESIDENTE", "TURMA_2A", "  "));
    }
}