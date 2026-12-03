
package com.arbolgenealogico.ui;

import com.arbolgenealogico.model.IntegranteFamilia;
import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.service.SistemaGenealogico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MenuConsolaTest {

    private SistemaGenealogico sistema;
    private StringWriter salida;
    private MenuConsola menu;

    @BeforeEach
    void setUp() {
        IntegranteFamilia raiz =
                new IntegranteFamilia("F01", "Carlos Pérez", 1950);

        sistema = new SistemaGenealogico(raiz);

        sistema.agregarIntegrante(
                new IntegranteFamilia("F02", "Andrés Pérez", 1975),
                "F01"
        );

        sistema.agregarIntegrante(
                new IntegranteFamilia("F03", "Juan Pérez", 2000),
                "F02"
        );

        salida = new StringWriter();

        // La salida se captura mediante System.out en estas pruebas.
        menu = crearMenu("");
    }

    private MenuConsola crearMenu(String entrada) {
        Scanner scanner = new Scanner(new StringReader(entrada));

        return new MenuConsola(sistema, scanner);
    }

    private String ejecutarConEntrada(String entrada) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try (PrintStream captura = new PrintStream(
                buffer, true, StandardCharsets.UTF_8)) {

            System.setOut(captura);

            MenuConsola menuPrueba = crearMenu(entrada);
            menuPrueba.ejecutar();

        } finally {
            System.setOut(original);
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }

    // =========================
    // MENÚ PRINCIPAL
    // =========================

    @Test
    void debeMostrarElMenuPrincipal() {
        String resultado = ejecutarConEntrada("0\n");

        assertTrue(resultado.contains("ÁRBOL GENEALÓGICO"));
        assertTrue(resultado.contains("1. Registrar integrante"));
        assertTrue(resultado.contains("13. Consultar conexiones y grado"));
        assertTrue(resultado.contains("0. Salir"));
        assertTrue(resultado.contains("Sistema finalizado."));
    }

    @Test
    void debeInformarCuandoLaOpcionNoEsValida() {
        String resultado = ejecutarConEntrada("99\n0\n");

        assertTrue(resultado.contains("Opción no válida."));
    }

    @Test
    void debeSolicitarUnNumeroCuandoLaOpcionNoEsEntera() {
        String resultado = ejecutarConEntrada("abc\n0\n");

        assertTrue(resultado.contains("Ingrese un número entero."));
    }

    // =========================
    // REGISTRAR INTEGRANTE
    // =========================

    @Test
    void debeRegistrarIntegranteDesdeElMenu() {
        String entrada = """
                1
                F04
                Laura Pérez
                2005
                F03
                0
                """;

        String resultado = ejecutarConEntrada(entrada);

        assertTrue(resultado.contains("Integrante registrado"));
        assertTrue(sistema.getArbol().contiene("F04"));
        assertTrue(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F04")
        );
    }

    @Test
    void debeInformarCuandoElProgenitorNoExiste() {
        String entrada = """
                1
                F04
                Laura Pérez
                2005
                F99
                0
                """;

        String resultado = ejecutarConEntrada(entrada);

        assertTrue(resultado.contains("Operación no realizada"));
        assertFalse(sistema.getArbol().contiene("F04"));
    }

    // =========================
    // VISUALIZAR Y BUSCAR
    // =========================

    @Test
    void debeVisualizarElArbolGenealogico() {
        String resultado = ejecutarConEntrada("2\n0\n");

        assertTrue(resultado.contains("Carlos Pérez"));
        assertTrue(resultado.contains("Andrés Pérez"));
        assertTrue(resultado.contains("Juan Pérez"));
    }

    @Test
    void debeEncontrarUnIntegrante() {
        String resultado = ejecutarConEntrada("3\nF02\n0\n");

        assertTrue(resultado.contains("Andrés Pérez"));
    }

    @Test
    void debeInformarCuandoNoEncuentraUnIntegrante() {
        String resultado = ejecutarConEntrada("3\nF99\n0\n");

        assertTrue(resultado.contains("No encontrado."));
    }

    // =========================
    // RECORRIDOS Y MÉTRICAS DEL ÁRBOL
    // =========================

    @Test
    void debeMostrarLosRecorridosDelArbol() {
        String resultado = ejecutarConEntrada("4\n0\n");

        assertTrue(resultado.contains("Profundidad (preorden)"));
        assertTrue(resultado.contains("Por niveles"));
        assertTrue(resultado.contains("F01"));
        assertTrue(resultado.contains("F02"));
        assertTrue(resultado.contains("F03"));
    }

    @Test
    void debeMostrarLasMetricasDelArbol() {
        String resultado = ejecutarConEntrada("5\nF02\n0\n");

        assertTrue(resultado.contains("Padre de línea"));
        assertTrue(resultado.contains("Carlos Pérez"));
        assertTrue(resultado.contains("Hijos"));
        assertTrue(resultado.contains("Nivel: 1"));
        assertTrue(resultado.contains("Altura del subárbol: 1"));
        assertTrue(resultado.contains("Altura total del árbol: 2"));
    }

    // =========================
    // ACTUALIZAR Y ELIMINAR
    // =========================

    @Test
    void debeActualizarUnIntegranteDesdeElMenu() {
        String entrada = """
                6
                F02
                Andrés Gómez
                1978
                0
                """;

        String resultado = ejecutarConEntrada(entrada);

        assertTrue(resultado.contains("Datos actualizados."));
        assertEquals(
                "Andrés Gómez",
                sistema.getArbol().buscar("F02").getNombreCompleto()
        );
    }

    @Test
    void debeEliminarUnIntegranteDesdeElMenu() {
        String resultado = ejecutarConEntrada("7\nF03\n0\n");

        assertTrue(resultado.contains("Integrante y sus vínculos adicionales eliminados."));
        assertFalse(sistema.getArbol().contiene("F03"));
        assertFalse(
                sistema.getGrafo()
                        .obtenerCopiaAdyacencia()
                        .containsKey("F03")
        );
    }

    @Test
    void noDebeEliminarUnIntegranteConDescendientes() {
        String resultado = ejecutarConEntrada("7\nF02\n0\n");

        assertTrue(resultado.contains("Operación no realizada"));
        assertTrue(sistema.getArbol().contiene("F02"));
    }

    // =========================
    // VÍNCULOS
    // =========================

    @Test
    void debeAgregarUnVinculoDesdeElMenu() {
        String entrada = """
                8
                F01
                F03
                6
                0
                """;

        String resultado = ejecutarConEntrada(entrada);

        assertTrue(resultado.contains("Vínculo creado en ambos sentidos."));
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
    void debeRechazarUnTipoDeVinculoInvalido() {
        String entrada = """
                8
                F01
                F03
                99
                0
                """;

        String resultado = ejecutarConEntrada(entrada);

        assertTrue(resultado.contains("Tipo de vínculo inválido."));
        assertFalse(
                sistema.getGrafo()
                        .estanConectadosDirectamente("F01", "F03")
        );
    }

    @Test
    void debeEliminarUnVinculoDesdeElMenu() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.AMISTAD_FAMILIAR
        );

        String resultado = ejecutarConEntrada("9\nF01\nF03\n0\n");

        assertTrue(resultado.contains("Vínculo eliminado."));
        assertFalse(
                sistema.getGrafo()
                        .estanConectadosDirectamente("F01", "F03")
        );
    }

    @Test
    void debeMostrarLosVinculosDeUnIntegrante() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.PRIMOS
        );

        String resultado = ejecutarConEntrada("10\nF01\n0\n");

        assertTrue(resultado.contains("F03"));
        assertTrue(resultado.contains("Primos"));
    }

    @Test
    void debeInformarCuandoNoHayVinculosAdicionales() {
        String resultado = ejecutarConEntrada("10\nF02\n0\n");

        assertTrue(resultado.contains("Sin vínculos adicionales."));
    }

    // =========================
    // RECORRIDOS DEL GRAFO
    // =========================

    @Test
    void debeMostrarLosRecorridosDelGrafo() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.HERMANOS
        );

        String resultado = ejecutarConEntrada("11\nF01\n0\n");

        assertTrue(resultado.contains("BFS:"));
        assertTrue(resultado.contains("DFS:"));
        assertTrue(resultado.contains("F03"));
    }

    @Test
    void debeMostrarElCaminoMasCorto() {
        sistema.agregarVinculo(
                "F01",
                "F02",
                TipoVinculo.HERMANOS
        );

        sistema.agregarVinculo(
                "F02",
                "F03",
                TipoVinculo.PRIMOS
        );

        String resultado = ejecutarConEntrada("12\nF01\nF03\n0\n");

        assertTrue(resultado.contains("Camino mínimo"));
        assertTrue(resultado.contains("F01 -> F02 -> F03"));
        assertTrue(resultado.contains("2 conexiones"));
    }

    @Test
    void debeInformarCuandoNoExisteUnCamino() {
        String resultado = ejecutarConEntrada("12\nF01\nF03\n0\n");

        assertTrue(
                resultado.contains(
                        "No existe una cadena de vínculos entre esos integrantes."
                )
        );
    }

    // =========================
    // MÉTRICAS DEL GRAFO
    // =========================

    @Test
    void debeMostrarLasMetricasDelGrafo() {
        sistema.agregarVinculo(
                "F01",
                "F03",
                TipoVinculo.HERMANOS
        );

        String resultado = ejecutarConEntrada("13\nF01\n0\n");

        assertTrue(resultado.contains("Vínculos directos"));
        assertTrue(resultado.contains("Grado: 1"));
        assertTrue(resultado.contains("Vértices: 3"));
        assertTrue(resultado.contains("Conexiones: 1"));
    }
}
