package br.unijorge.urnacidada.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CargoTest {

    @Test
    void presidente_deveSerMajoritarioComDoisDigitosESemLegenda() {
        Cargo presidente = new Presidente();

        assertEquals("PRESIDENTE", presidente.getId());
        assertEquals("Presidente", presidente.getNome());
        assertEquals(2, presidente.quantidadeDigitos());
        assertEquals(TipoEleicao.MAJORITARIA, presidente.tipoEleicao());
        assertFalse(presidente.permiteVotoLegenda());
    }

    @Test
    void deputadoFederal_deveSerProporcionalComQuatroDigitosEComLegenda() {
        Cargo deputado = new DeputadoFederal();

        assertEquals("DEPUTADO_FEDERAL", deputado.getId());
        assertEquals("Deputado Federal", deputado.getNome());
        assertEquals(4, deputado.quantidadeDigitos());
        assertEquals(TipoEleicao.PROPORCIONAL, deputado.tipoEleicao());
        assertTrue(deputado.permiteVotoLegenda());
    }

    @Test
    void cargosComMesmoId_devemSerIguais() {
        Cargo p1 = new Presidente();
        Cargo p2 = new Presidente();

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}