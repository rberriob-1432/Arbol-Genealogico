
package com.arbolgenealogico.graph;

import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.model.Vinculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GrafoFamiliarTest {

    private GrafoFamiliar grafo;

    @BeforeEach
    void configurarGrafo() {
        grafo = new GrafoFamiliar();

        grafo.agregarVertice("F01");
        grafo.agregarVertice("F02");
        grafo.agregarVertice("F03");
        grafo.agregarVertice("F04");
        grafo.agregarVertice("F05");
        grafo.agregarVertice("F06");

        grafo.agregarVinculo("F01", "F02", TipoVinculo.HERMANOS);
        grafo.agregarVinculo("F01", "F03", TipoVinculo.HERMANOS);
        grafo.agregarVinculo("F02", "F04", TipoVinculo.PRIMOS);
        grafo.agregarVinculo("F02", "F05", TipoVinculo.TIO_SOBRINO);
    }

    // ==========================================
    // PRUEBAS DE VÉRTICES
    // ==========================================

    @Test
    void debeAgregarVerticeCorrectamente() {
        GrafoFamiliar nuevoGrafo = new GrafoFamiliar();

        nuevoGrafo.agregarVertice("F01");

        assertEquals(1, nuevoGrafo.cantidadVertices());
    }

    @Test
    void debeNormalizarIdentificadorDelVertice() {
        GrafoFamiliar nuevoGrafo = new GrafoFamiliar();

        nuevoGrafo.agregarVertice(" f01 ");

        assertEquals(1, nuevoGrafo.cantidadVertices());
        assertEquals(0, nuevoGrafo.grado("F01"));
    }

    @Test
    void noDebeDuplicarVertices() {
        grafo.agregarVertice("F01");

        assertEquals(6, grafo.cantidadVertices());
    }

    @Test
    void noDebeAceptarIdentificadorNuloAlAgregarVertice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.agregarVertice(null)
        );
    }

    @Test
    void noDebeAceptarIdentificadorVacioAlAgregarVertice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.agregarVertice("   ")
        );
    }

    @Test
    void debeEliminarVerticeYSusConexiones() {
        grafo.eliminarVertice("F02");

        assertEquals(5, grafo.cantidadVertices());

        assertFalse(
                grafo.obtenerCopiaAdyacencia().containsKey("F02")
        );

        assertFalse(
                grafo.estanConectadosDirectamente("F01", "F03") == false
        );

        assertEquals(0, grafo.grado("F04"));
        assertEquals(0, grafo.grado("F05"));
        assertEquals(1, grafo.cantidadAristas());
    }

    @Test
    void noDebeEliminarVerticeInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.eliminarVertice("F99")
        );
    }

    // ==========================================
    // PRUEBAS DE VÍNCULOS
    // ==========================================

    @Test
    void debeAgregarVinculoEnAmbasDirecciones() {
        assertTrue(grafo.estanConectadosDirectamente("F01", "F02"));
        assertTrue(grafo.estanConectadosDirectamente("F02", "F01"));
    }

    @Test
    void debeGuardarElTipoDeVinculo() {
        List<Vinculo> vinculos = grafo.adyacentes("F01");

        assertEquals(2, vinculos.size());
        assertEquals(
                TipoVinculo.HERMANOS,
                vinculos.get(0).type()
        );
    }

    @Test
    void noDebeAgregarVinculoEntreUnIntegranteConsigoMismo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.agregarVinculo(
                        "F01",
                        "F01",
                        TipoVinculo.HERMANOS
                )
        );
    }

    @Test
    void noDebeAgregarVinculoConVerticeInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.agregarVinculo(
                        "F01",
                        "F99",
                        TipoVinculo.HERMANOS
                )
        );
    }

    @Test
    void noDebeAgregarVinculoDuplicado() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.agregarVinculo(
                        "F01",
                        "F02",
                        TipoVinculo.PRIMOS
                )
        );

        assertEquals(4, grafo.cantidadAristas());
    }

    @Test
    void noDebeAgregarVinculoConTipoNulo() {
        assertThrows(
                NullPointerException.class,
                () -> grafo.agregarVinculo("F01", "F06", null)
        );
    }

    @Test
    void debeEliminarVinculoEnAmbasDirecciones() {
        grafo.eliminarVinculo("F01", "F02");

        assertFalse(grafo.estanConectadosDirectamente("F01", "F02"));
        assertFalse(grafo.estanConectadosDirectamente("F02", "F01"));
        assertEquals(3, grafo.cantidadAristas());
    }

    @Test
    void noDebeEliminarVinculoInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.eliminarVinculo("F01", "F06")
        );
    }

    @Test
    void noDebeEliminarVinculoConVerticeInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.eliminarVinculo("F01", "F99")
        );
    }

    // ==========================================
    // PRUEBAS DE ADYACENCIA Y GRADO
    // ==========================================

    @Test
    void debeObtenerLosAdyacentesDeUnVertice() {
        List<String> adyacentes = grafo.adyacentes("F01")
                .stream()
                .map(Vinculo::idIntegrante)
                .toList();

        assertEquals(List.of("F02", "F03"), adyacentes);
    }

    @Test
    void noDebePermitirModificarLaListaDeAdyacentes() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> grafo.adyacentes("F01").clear()
        );
    }

    @Test
    void debeCalcularGradoDeUnVertice() {
        assertEquals(2, grafo.grado("F01"));
        assertEquals(3, grafo.grado("F02"));
        assertEquals(0, grafo.grado("F06"));
    }

    @Test
    void debeCalcularCantidadDeVertices() {
        assertEquals(6, grafo.cantidadVertices());
    }

    @Test
    void debeCalcularCantidadDeAristas() {
        assertEquals(4, grafo.cantidadAristas());
    }

    @Test
    void noDebeConsultarAdyacentesDeUnVerticeInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.adyacentes("F99")
        );
    }

    // ==========================================
    // PRUEBAS BFS Y DFS
    // ==========================================

    @Test
    void debeRecorrerElGrafoEnAnchura() {
        List<String> recorrido = grafo.recorridoAnchura("F01");

        assertEquals(
                List.of("F01", "F02", "F03", "F04", "F05"),
                recorrido
        );
    }

    @Test
    void debeRecorrerElGrafoEnProfundidad() {
        List<String> recorrido = grafo.recorridoProfundidad("F01");

        assertEquals(
                List.of("F01", "F02", "F04", "F05", "F03"),
                recorrido
        );
    }

    @Test
    void losRecorridosNoDebenRepetirVertices() {
        List<String> anchura = grafo.recorridoAnchura("F01");
        List<String> profundidad = grafo.recorridoProfundidad("F01");

        assertEquals(
                anchura.size(),
                anchura.stream().distinct().count()
        );

        assertEquals(
                profundidad.size(),
                profundidad.stream().distinct().count()
        );
    }

    @Test
    void debePermitirRecorrerUnVerticeAislado() {
        assertEquals(
                List.of("F06"),
                grafo.recorridoAnchura("F06")
        );

        assertEquals(
                List.of("F06"),
                grafo.recorridoProfundidad("F06")
        );
    }

    @Test
    void noDebeRecorrerDesdeUnVerticeInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.recorridoAnchura("F99")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.recorridoProfundidad("F99")
        );
    }

    // ==========================================
    // PRUEBAS DE CAMINO MÁS CORTO
    // ==========================================

    @Test
    void debeEncontrarElCaminoMasCorto() {
        List<String> camino = grafo.caminoMasCorto("F01", "F04");

        assertEquals(
                List.of("F01", "F02", "F04"),
                camino
        );
    }

    @Test
    void debeRetornarCaminoVacioCuandoNoHayConexion() {
        List<String> camino = grafo.caminoMasCorto("F01", "F06");

        assertTrue(camino.isEmpty());
    }

    @Test
    void debeRetornarElMismoVerticeCuandoOrigenYDestinoCoinciden() {
        assertEquals(
                List.of("F01"),
                grafo.caminoMasCorto("F01", "F01")
        );
    }

    @Test
    void noDebeBuscarCaminoConVerticesInexistentes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.caminoMasCorto("F99", "F01")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> grafo.caminoMasCorto("F01", "F99")
        );
    }

    // ==========================================
    // PRUEBAS DE COPIA DE ADYACENCIA
    // ==========================================

    @Test
    void debeObtenerUnaCopiaInmutableDeLaAdyacencia() {
        Map<String, List<Vinculo>> copia =
                grafo.obtenerCopiaAdyacencia();

        assertEquals(6, copia.size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> copia.clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> copia.get("F01").clear()
        );
    }
}
