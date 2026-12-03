package com.arbolgenealogico.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntegranteFamiliaTest {

    @Test
    void debeCrearIntegranteConDatosValidos() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos Rivera", 1980);

        assertEquals("F01", integrante.getId());
        assertEquals("Carlos Rivera", integrante.getNombreCompleto());
        assertEquals(1980, integrante.getAnioNacimiento());
    }

    @Test
    void debeNormalizarIdentificadorYNombre() {
        IntegranteFamilia integrante =
                new IntegranteFamilia(" f01 ", " Carlos Rivera ", 1980);

        assertEquals("F01", integrante.getId());
        assertEquals("Carlos Rivera", integrante.getNombreCompleto());
    }

    @Test
    void noDebeAceptarIdentificadorNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia(null, "Carlos", 1980));
    }

    @Test
    void noDebeAceptarIdentificadorVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia("   ", "Carlos", 1980));
    }

    @Test
    void noDebeAceptarNombreNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia("F01", null, 1980));
    }

    @Test
    void noDebeAceptarNombreVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia("F01", "   ", 1980));
    }

    @Test
    void noDebeAceptarAnioNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia("F01", "Carlos", -1));
    }

    @Test
    void noDebeAceptarAnioSuperiorA2100() {
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteFamilia("F01", "Carlos", 2101));
    }

    @Test
    void debeAceptarLimitesDelAnio() {
        assertDoesNotThrow(
                () -> new IntegranteFamilia("F01", "Carlos", 0));

        assertDoesNotThrow(
                () -> new IntegranteFamilia("F02", "Andres", 2100));
    }

    @Test
    void debeActualizarDatosCorrectamente() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        integrante.actualizarDatos("Andres Rivera", 1985);

        assertEquals("Andres Rivera", integrante.getNombreCompleto());
        assertEquals(1985, integrante.getAnioNacimiento());
    }

    @Test
    void debeNormalizarNombreAlActualizar() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        integrante.actualizarDatos(" Andres Rivera ", 1985);

        assertEquals("Andres Rivera", integrante.getNombreCompleto());
    }

    @Test
    void noDebeActualizarConNombreInvalido() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        assertThrows(IllegalArgumentException.class,
                () -> integrante.actualizarDatos(" ", 1985));

        assertEquals("Carlos", integrante.getNombreCompleto());
        assertEquals(1980, integrante.getAnioNacimiento());
    }

    @Test
    void noDebeActualizarConAnioInvalido() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        assertThrows(IllegalArgumentException.class,
                () -> integrante.actualizarDatos("Andres", 2200));

        assertEquals("Carlos", integrante.getNombreCompleto());
        assertEquals(1980, integrante.getAnioNacimiento());
    }

    @Test
    void dosIntegrantesConElMismoIdDebenSerIguales() {
        IntegranteFamilia persona1 =
                new IntegranteFamilia("F01", "Carlos", 1980);

        IntegranteFamilia persona2 =
                new IntegranteFamilia("F01", "Andres", 1990);

        assertEquals(persona1, persona2);
    }

    @Test
    void dosIntegrantesConIdsDiferentesNoDebenSerIguales() {
        IntegranteFamilia persona1 =
                new IntegranteFamilia("F01", "Carlos", 1980);

        IntegranteFamilia persona2 =
                new IntegranteFamilia("F02", "Carlos", 1980);

        assertNotEquals(persona1, persona2);
    }

    @Test
    void integrantesIgualesDebenTenerElMismoHashCode() {
        IntegranteFamilia persona1 =
                new IntegranteFamilia("F01", "Carlos", 1980);

        IntegranteFamilia persona2 =
                new IntegranteFamilia("F01", "Andres", 1990);

        assertEquals(persona1.hashCode(), persona2.hashCode());
    }

    @Test
    void noDebeSerIgualANull() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        assertNotEquals(null, integrante);
    }

    @Test
    void debeRepresentarElIntegranteComoTexto() {
        IntegranteFamilia integrante =
                new IntegranteFamilia("F01", "Carlos", 1980);

        assertEquals("F01 - Carlos (1980)", integrante.toString());
    }
}
