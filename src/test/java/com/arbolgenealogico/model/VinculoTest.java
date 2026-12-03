package com.arbolgenealogico.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VinculoTest {

    @Test
    void debeCrearVinculoValido() {
        Vinculo vinculo =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        assertEquals("F01", vinculo.idIntegrante());
        assertEquals(TipoVinculo.HERMANOS, vinculo.type());
    }

    @Test
    void noDebeAceptarIdentificadorNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vinculo(null, TipoVinculo.HERMANOS));
    }

    @Test
    void noDebeAceptarIdentificadorVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vinculo("   ", TipoVinculo.HERMANOS));
    }

    @Test
    void noDebeAceptarTipoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vinculo("F01", null));
    }

    @Test
    void dosVinculosConLosMismosDatosDebenSerIguales() {
        Vinculo vinculo1 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        Vinculo vinculo2 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        assertEquals(vinculo1, vinculo2);
    }

    @Test
    void dosVinculosConTiposDiferentesNoDebenSerIguales() {
        Vinculo vinculo1 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        Vinculo vinculo2 =
                new Vinculo("F01", TipoVinculo.PRIMOS);

        assertNotEquals(vinculo1, vinculo2);
    }

    @Test
    void dosVinculosConIdsDiferentesNoDebenSerIguales() {
        Vinculo vinculo1 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        Vinculo vinculo2 =
                new Vinculo("F02", TipoVinculo.HERMANOS);

        assertNotEquals(vinculo1, vinculo2);
    }

    @Test
    void vinculosIgualesDebenTenerElMismoHashCode() {
        Vinculo vinculo1 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        Vinculo vinculo2 =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        assertEquals(vinculo1.hashCode(), vinculo2.hashCode());
    }

    @Test
    void debeRepresentarElVinculoComoTexto() {
        Vinculo vinculo =
                new Vinculo("F01", TipoVinculo.HERMANOS);

        assertEquals(
                "Vinculo[idIntegrante=F01, type=Hermanos]",
                vinculo.toString()
        );
    }
}
