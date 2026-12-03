package com.arbolgenealogico.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoVinculoTest {

    @Test
    void debeContenerTodosLosTiposDeVinculo() {
        assertEquals(6, TipoVinculo.values().length);
    }

    @Test
    void debeTenerLasEtiquetasCorrectas() {
        assertAll(
                () -> assertEquals("Pareja",
                        TipoVinculo.PAREJA.getEtiqueta()),

                () -> assertEquals("Hermanos",
                        TipoVinculo.HERMANOS.getEtiqueta()),

                () -> assertEquals("Tío/sobrino",
                        TipoVinculo.TIO_SOBRINO.getEtiqueta()),

                () -> assertEquals("Primos",
                        TipoVinculo.PRIMOS.getEtiqueta()),

                () -> assertEquals("Padrino/ahijado",
                        TipoVinculo.PADRINO_AHIJADO.getEtiqueta()),

                () -> assertEquals("Amistad familiar",
                        TipoVinculo.AMISTAD_FAMILIAR.getEtiqueta())
        );
    }

    @Test
    void toStringDebeDevolverLaEtiqueta() {
        assertEquals("Hermanos", TipoVinculo.HERMANOS.toString());
    }

    @Test
    void debePermitirObtenerUnTipoPorSuNombre() {
        assertEquals(
                TipoVinculo.HERMANOS,
                TipoVinculo.valueOf("HERMANOS")
        );
    }
}
