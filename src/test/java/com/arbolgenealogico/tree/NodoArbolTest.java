package com.arbolgenealogico.tree;

import com.arbolgenealogico.model.IntegranteFamilia;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NodoArbolTest {

    private IntegranteFamilia crearIntegrante(String id) {
        return new IntegranteFamilia(id, "Persona " + id, 1980);
    }

    @Test
    void debeCrearNodoConIntegranteValido() {
        NodoArbol nodo = new NodoArbol(crearIntegrante("F01"));

        assertEquals("F01", nodo.getIntegrante().getId());
        assertNull(nodo.getPadre());
        assertTrue(nodo.esHoja());
    }

    @Test
    void noDebeAceptarIntegranteNulo() {
        assertThrows(
                NullPointerException.class,
                () -> new NodoArbol(null)
        );
    }

    @Test
    void debeAgregarHijoYEstablecerSuPadre() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));

        padre.agregarHijo(hijo);

        assertEquals(1, padre.getHijos().size());
        assertSame(padre, hijo.getPadre());
        assertFalse(padre.esHoja());
        assertTrue(hijo.esHoja());
    }

    @Test
    void noDebeAceptarHijoNulo() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));

        assertThrows(
                NullPointerException.class,
                () -> padre.agregarHijo(null)
        );
    }

    @Test
    void noDebePermitirQueUnNodoSeaHijoDeSiMismo() {
        NodoArbol nodo = new NodoArbol(crearIntegrante("F01"));

        assertThrows(
                IllegalArgumentException.class,
                () -> nodo.agregarHijo(nodo)
        );
    }

    @Test
    void noDebePermitirAgregarElMismoHijoDosVeces() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));

        padre.agregarHijo(hijo);

        assertThrows(
                IllegalArgumentException.class,
                () -> padre.agregarHijo(hijo)
        );

        assertEquals(1, padre.getHijos().size());
    }

    @Test
    void noDebePermitirQueUnHijoTengaDosPadres() {
        NodoArbol padre1 = new NodoArbol(crearIntegrante("F01"));
        NodoArbol padre2 = new NodoArbol(crearIntegrante("F02"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F03"));

        padre1.agregarHijo(hijo);

        assertThrows(
                IllegalArgumentException.class,
                () -> padre2.agregarHijo(hijo)
        );

        assertSame(padre1, hijo.getPadre());
        assertTrue(padre2.getHijos().isEmpty());
    }

    @Test
    void noDebePermitirCrearUnCiclo() {
        NodoArbol raiz = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));
        NodoArbol nieto = new NodoArbol(crearIntegrante("F03"));

        raiz.agregarHijo(hijo);
        hijo.agregarHijo(nieto);

        assertThrows(
                IllegalArgumentException.class,
                () -> nieto.agregarHijo(raiz)
        );

        assertNull(raiz.getPadre());
    }

    @Test
    void debeEliminarHijoYDesvincularSuPadre() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));

        padre.agregarHijo(hijo);

        assertTrue(padre.eliminarHijo(hijo));
        assertTrue(padre.getHijos().isEmpty());
        assertNull(hijo.getPadre());
    }

    @Test
    void debeRetornarFalseAlEliminarUnHijoInexistente() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));

        assertFalse(padre.eliminarHijo(hijo));
    }

    @Test
    void noDebePermitirModificarLaListaDeHijos() {
        NodoArbol padre = new NodoArbol(crearIntegrante("F01"));
        NodoArbol hijo = new NodoArbol(crearIntegrante("F02"));

        padre.agregarHijo(hijo);

        assertThrows(
                UnsupportedOperationException.class,
                () -> padre.getHijos().clear()
        );
    }
}
