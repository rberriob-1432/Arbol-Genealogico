
package com.arbolgenealogico.tree;

import com.arbolgenealogico.model.IntegranteFamilia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArbolGenealogicoTest {

    private ArbolGenealogico arbol;

    private IntegranteFamilia integrante(
            String id,
            String nombre,
            int anio
    ) {
        return new IntegranteFamilia(id, nombre, anio);
    }

    @BeforeEach
    void configurarArbol() {
        arbol = new ArbolGenealogico(
                integrante("F01", "Alberto", 1932)
        );

        arbol.agregar(integrante("F02", "Carlos", 1958), "F01");
        arbol.agregar(integrante("F03", "Lucia", 1961), "F01");
        arbol.agregar(integrante("F04", "Daniel", 1982), "F02");
        arbol.agregar(integrante("F05", "Mateo", 2007), "F04");
    }

    @Test
    void debeCrearArbolConRaizValida() {
        assertEquals("F01", arbol.getRaiz().getId());
        assertEquals(5, arbol.integrantes().size());
    }

    @Test
    void noDebeAceptarRaizNula() {
        assertThrows(
                NullPointerException.class,
                () -> new ArbolGenealogico(null)
        );
    }

    @Test
    void debeBuscarIntegranteExistente() {
        assertNotNull(arbol.buscar("F02"));
        assertEquals("Carlos", arbol.buscar("F02").getNombreCompleto());
    }

    @Test
    void debeNormalizarIdentificadorEnLaBusqueda() {
        assertNotNull(arbol.buscar(" f02 "));
        assertTrue(arbol.contiene(" f02 "));
    }

    @Test
    void debeRetornarNullCuandoNoExisteElIntegrante() {
        assertNull(arbol.buscar("F99"));
        assertFalse(arbol.contiene("F99"));
    }

    @Test
    void debeAgregarIntegranteCorrectamente() {
        arbol.agregar(integrante("F06", "Emma", 2010), "F05");

        assertTrue(arbol.contiene("F06"));
        assertEquals(4, arbol.nivelDe("F06"));
        assertEquals("F05", arbol.padreDe("F06").getId());
    }

    @Test
    void noDebeAgregarIntegranteDuplicado() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.agregar(
                        integrante("F02", "Otro Carlos", 1990),
                        "F01"
                )
        );

        assertEquals(5, arbol.integrantes().size());
    }

    @Test
    void noDebeAgregarIntegranteConPadreInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.agregar(
                        integrante("F06", "Emma", 2010),
                        "F99"
                )
        );

        assertFalse(arbol.contiene("F06"));
    }

    @Test
    void noDebeAgregarIntegranteNulo() {
        assertThrows(
                NullPointerException.class,
                () -> arbol.agregar(null, "F01")
        );
    }

    @Test
    void debeActualizarDatosDelIntegrante() {
        arbol.actualizarDatos("F02", "Carlos Rivera", 1960);

        assertEquals(
                "Carlos Rivera",
                arbol.buscar("F02").getNombreCompleto()
        );

        assertEquals(1960, arbol.buscar("F02").getAnioNacimiento());
    }

    @Test
    void noDebeActualizarIntegranteInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.actualizarDatos("F99", "Persona", 1990)
        );
    }

    @Test
    void debeObtenerLosHijosDeUnIntegrante() {
        List<IntegranteFamilia> hijos = arbol.hijosDe("F01");

        assertEquals(2, hijos.size());
        assertEquals(
                List.of("F02", "F03"),
                hijos.stream().map(IntegranteFamilia::getId).toList()
        );
    }

    @Test
    void debeObtenerElPadreDeUnIntegrante() {
        assertEquals("F01", arbol.padreDe("F02").getId());
    }

    @Test
    void laRaizNoDebeTenerPadre() {
        assertNull(arbol.padreDe("F01"));
    }

    @Test
    void debeCalcularNivelesCorrectamente() {
        assertEquals(0, arbol.nivelDe("F01"));
        assertEquals(1, arbol.nivelDe("F02"));
        assertEquals(2, arbol.nivelDe("F04"));
        assertEquals(3, arbol.nivelDe("F05"));
    }

    @Test
    void debeCalcularAlturaTotal() {
        assertEquals(3, arbol.altura());
    }

    @Test
    void debeCalcularAlturaDeCadaSubarbol() {
        assertEquals(3, arbol.alturaDe("F01"));
        assertEquals(2, arbol.alturaDe("F02"));
        assertEquals(1, arbol.alturaDe("F04"));
        assertEquals(0, arbol.alturaDe("F05"));
    }

    @Test
    void debeRecorrerElArbolEnProfundidad() {
        List<String> recorrido = arbol.recorridoProfundidad()
                .stream()
                .map(IntegranteFamilia::getId)
                .toList();

        assertEquals(
                List.of("F01", "F02", "F04", "F05", "F03"),
                recorrido
        );
    }

    @Test
    void debeRecorrerElArbolEnAnchura() {
        List<String> recorrido = arbol.recorridoAnchura()
                .stream()
                .map(IntegranteFamilia::getId)
                .toList();

        assertEquals(
                List.of("F01", "F02", "F03", "F04", "F05"),
                recorrido
        );
    }

    @Test
    void debeEliminarUnaHojaCorrectamente() {
        arbol.eliminarHoja("F05");

        assertFalse(arbol.contiene("F05"));
        assertEquals(4, arbol.integrantes().size());
        assertTrue(arbol.hijosDe("F04").isEmpty());
    }

    @Test
    void noDebeEliminarLaRaiz() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.eliminarHoja("F01")
        );

        assertTrue(arbol.contiene("F01"));
    }

    @Test
    void noDebeEliminarUnIntegranteConDescendientes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.eliminarHoja("F02")
        );

        assertTrue(arbol.contiene("F02"));
    }

    @Test
    void noDebeEliminarUnIntegranteInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> arbol.eliminarHoja("F99")
        );
    }

    @Test
    void debeActualizarLaEstructuraDelPadreAlEliminarUnaHoja() {
        arbol.eliminarHoja("F05");

        assertEquals("F02", arbol.padreDe("F04").getId());
        assertTrue(arbol.hijosDe("F04").isEmpty());
    }

    @Test
    void debeRepresentarElArbolConUnaEstructuraJerarquica() {
        String representacion = arbol.representar();

        assertTrue(representacion.contains("Alberto"));
        assertTrue(representacion.contains("Carlos"));
        assertTrue(representacion.contains("Mateo"));
        assertTrue(representacion.contains("└──"));
    }

    @Test
    void noDebePermitirModificarLaColeccionDeIntegrantes() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> arbol.integrantes().clear()
        );
    }
}
