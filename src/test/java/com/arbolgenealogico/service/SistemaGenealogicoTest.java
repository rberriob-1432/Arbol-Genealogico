
package com.arbolgenealogico.service;

import com.arbolgenealogico.model.IntegranteFamilia;
import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.model.Vinculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SistemaGenealogicoTest {

    private SistemaGenealogico sistema;
    private IntegranteFamilia raiz;
    private IntegranteFamilia hijo;
    private IntegranteFamilia nieto;

    @BeforeEach
    void setUp() {
        raiz = new IntegranteFamilia("F01", "Carlos Pérez", 1950);
        hijo = new IntegranteFamilia("F02", "Andrés Pérez", 1975);
        nieto = new IntegranteFamilia("F03", "Juan Pérez", 2000);

        sistema = new SistemaGenealogico(raiz);
        sistema.agregarIntegrante(hijo, "F01");
        sistema.agregarIntegrante(nieto, "F02");
    }

    // CONSTRUCTOR

    @Test
    void debeCrearSistemaConRaizEnAmbasEstructuras() {
        SistemaGenealogico nuevoSistema =
                new SistemaGenealogico(raiz);

        assertEquals("F01", nuevoSistema.getArbol().getRaiz().getId());

        assertTrue(
                nuevoSistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F01")
        );

        assertEquals(1, nuevoSistema.getGrafo().cantidadVertices());
    }

    @Test
    void noDebeCrearSistemaConRaizNula() {
        assertThrows(
                NullPointerException.class,
                () -> new SistemaGenealogico(null)
        );
    }

    // AGREGAR INTEGRANTES

    @Test
    void debeAgregarIntegranteAlArbolYAlGrafo() {
        IntegranteFamilia nuevo =
                new IntegranteFamilia("F04", "Laura Pérez", 2005);

        sistema.agregarIntegrante(nuevo, "F03");

        assertTrue(sistema.getArbol().contiene("F04"));
        assertTrue(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F04")
        );

        assertEquals(4, sistema.getGrafo().cantidadVertices());
    }

    @Test
    void noDebeAgregarIntegranteNulo() {
        assertThrows(
                NullPointerException.class,
                () -> sistema.agregarIntegrante(null, "F01")
        );

        assertEquals(3, sistema.getGrafo().cantidadVertices());
    }

    @Test
    void noDebeAgregarIntegranteConIdDuplicado() {
        IntegranteFamilia duplicado =
                new IntegranteFamilia("F02", "Otro nombre", 1990);

        assertThrows(
                IllegalStateException.class,
                () -> sistema.agregarIntegrante(duplicado, "F01")
        );

        assertEquals(3, sistema.getGrafo().cantidadVertices());

        assertEquals(
                "Andrés Pérez",
                sistema.getArbol().buscar("F02").getNombreCompleto()
        );
    }

    @Test
    void noDebeAgregarIntegranteConProgenitorInexistente() {
        IntegranteFamilia nuevo =
                new IntegranteFamilia("F04", "Laura Pérez", 2005);

        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.agregarIntegrante(nuevo, "F99")
        );

        assertFalse(sistema.getArbol().contiene("F04"));

        assertFalse(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F04")
        );

        assertEquals(3, sistema.getGrafo().cantidadVertices());
    }

    @Test
    void debeDetectarIntegranteExistenteSoloEnElGrafo() {
        sistema.getGrafo().agregarVertice("F04");

        IntegranteFamilia integrante =
                new IntegranteFamilia("F04", "Laura Pérez", 2005);

        assertThrows(
                IllegalStateException.class,
                () -> sistema.agregarIntegrante(integrante, "F01")
        );

        assertFalse(sistema.getArbol().contiene("F04"));
        assertEquals(4, sistema.getGrafo().cantidadVertices());
    }

    // ACTUALIZAR INTEGRANTES

    @Test
    void debeActualizarIntegrante() {
        sistema.actualizarIntegrante("F02", "Andrés Gómez", 1978);

        IntegranteFamilia actualizado =
                sistema.getArbol().buscar("F02");

        assertEquals("Andrés Gómez", actualizado.getNombreCompleto());
        assertEquals(1978, actualizado.getAnioNacimiento());
    }

    @Test
    void noDebeActualizarIntegranteInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.actualizarIntegrante("F99", "Desconocido", 1990)
        );
    }

    // ELIMINAR INTEGRANTES

    @Test
    void debeEliminarIntegranteDeAmbasEstructuras() {
        sistema.eliminarIntegrante("F03");

        assertFalse(sistema.getArbol().contiene("F03"));

        assertFalse(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F03")
        );

        assertEquals(2, sistema.getGrafo().cantidadVertices());
    }

    @Test
    void debeEliminarTambienLosVinculosDelIntegrante() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.AMISTAD_FAMILIAR
        );

        sistema.eliminarIntegrante("F03");

        assertFalse(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F03")
        );

        assertEquals(0, sistema.getGrafo().cantidadAristas());
        assertEquals(2, sistema.getGrafo().cantidadVertices());
        assertEquals(0, sistema.getGrafo().grado("F01"));
    }

    @Test
    void noDebeEliminarIntegranteConDescendientes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.eliminarIntegrante("F02")
        );

        assertTrue(sistema.getArbol().contiene("F02"));

        assertTrue(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F02")
        );

        assertEquals(3, sistema.getGrafo().cantidadVertices());
    }

    @Test
    void noDebeEliminarLaRaiz() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.eliminarIntegrante("F01")
        );

        assertTrue(sistema.getArbol().contiene("F01"));

        assertTrue(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F01")
        );
    }

    @Test
    void debeDetectarIntegranteAusenteEnElGrafoAntesDeEliminarlo() {
        sistema.getGrafo().eliminarVertice("F03");

        assertThrows(
                IllegalStateException.class,
                () -> sistema.eliminarIntegrante("F03")
        );

        assertTrue(sistema.getArbol().contiene("F03"));
    }

    // VÍNCULOS

    @Test
    void debeAgregarVinculoEntreIntegrantes() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.AMISTAD_FAMILIAR
        );

        assertTrue(
                sistema.getGrafo()
                        .estanConectadosDirectamente("F01", "F03")
        );

        assertEquals(
                TipoVinculo.AMISTAD_FAMILIAR,
                sistema.vinculosDe("F01").get(0).type()
        );
    }

    @Test
    void debeEliminarVinculoEntreIntegrantes() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.AMISTAD_FAMILIAR
        );

        sistema.eliminarVinculo("F01", "F03");

        assertFalse(
                sistema.getGrafo()
                        .estanConectadosDirectamente("F01", "F03")
        );
    }

    @Test
    void noDebeAgregarVinculoConIntegranteInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.agregarVinculo(
                        "F01",
                        "F99",
                        TipoVinculo.HERMANOS
                )
        );
    }

    @Test
    void noDebeAgregarVinculoDuplicado() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.HERMANOS
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.agregarVinculo(
                        "F01",
                        "F03",
                        TipoVinculo.PRIMOS
                )
        );
    }

    @Test
    void noDebeEliminarVinculoInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.eliminarVinculo("F01", "F03")
        );
    }

    // CONSULTAS

    @Test
    void debeConsultarVinculosDeUnIntegrante() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.PRIMOS
        );

        List<Vinculo> vinculos = sistema.vinculosDe("F01");

        assertEquals(1, vinculos.size());
        assertEquals("F03", vinculos.get(0).idIntegrante());
    }

    @Test
    void debeRetornarListaVaciaCuandoNoTieneVinculos() {
        assertTrue(sistema.vinculosDe("F02").isEmpty());
    }

    @Test
    void noDebeConsultarVinculosDeIntegranteInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.vinculosDe("F99")
        );
    }

    @Test
    void debeMantenerIndependientesElArbolYLosVinculosAdicionales() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.AMISTAD_FAMILIAR
        );

        assertEquals("F02", sistema.getArbol().padreDe("F03").getId());

        assertTrue(
                sistema.getGrafo()
                        .estanConectadosDirectamente("F01", "F03")
        );
    }
}
