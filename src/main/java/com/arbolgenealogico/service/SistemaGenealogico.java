
package com.arbolgenealogico.service;

import com.arbolgenealogico.graph.GrafoFamiliar;
import com.arbolgenealogico.model.IntegranteFamilia;
import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.model.Vinculo;
import com.arbolgenealogico.tree.ArbolGenealogico;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Coordina el árbol genealógico y el grafo familiar.
 * Ambas estructuras deben compartir los mismos integrantes.
 */
public class SistemaGenealogico {

    private final ArbolGenealogico arbol;
    private final GrafoFamiliar grafo;

    public SistemaGenealogico(IntegranteFamilia root) {
        Objects.requireNonNull(
                root,
                "El integrante raíz es obligatorio."
        );

        this.arbol = new ArbolGenealogico(root);
        this.grafo = new GrafoFamiliar();

        this.grafo.agregarVertice(root.getId());
    }

    public ArbolGenealogico getArbol() {
        return arbol;
    }

    public GrafoFamiliar getGrafo() {
        return grafo;
    }

    public void agregarIntegrante(
            IntegranteFamilia member,
            String lineageParentId
    ) {
        Objects.requireNonNull(
                member,
                "El integrante es obligatorio."
        );

        String id = member.getId();

        Map<String, List<Vinculo>> adjacency =
                grafo.obtenerCopiaAdyacencia();

        if (adjacency.containsKey(id)) {
            throw new IllegalStateException(
                    "El integrante ya existe en el grafo."
            );
        }
        arbol.agregar(member, lineageParentId);

        try {
            grafo.agregarVertice(id);

        } catch (RuntimeException exception) {

            try {
                arbol.eliminarHoja(id);
            } catch (RuntimeException rollbackException) {
                exception.addSuppressed(rollbackException);
            }

            throw exception;
        }
    }

    public void actualizarIntegrante(
            String id,
            String name,
            int year
    ) {
        arbol.actualizarDatos(id, name, year);
    }

    public void eliminarIntegrante(String id) {
        Map<String, List<Vinculo>> adjacency =
                grafo.obtenerCopiaAdyacencia();

        String normalizedId = id == null
                ? ""
                : id.trim().toUpperCase();

        if (!adjacency.containsKey(normalizedId)) {
            throw new IllegalStateException(
                    "El integrante no existe en el grafo. "
                            + "Las estructuras podrían estar desincronizadas."
            );
        }
        arbol.eliminarHoja(normalizedId);
        grafo.eliminarVertice(normalizedId);
    }

    public void agregarVinculo(
            String a,
            String b,
            TipoVinculo type
    ) {
        grafo.agregarVinculo(a, b, type);
    }

    public void eliminarVinculo(String a, String b) {
        grafo.eliminarVinculo(a, b);
    }

    public List<Vinculo> vinculosDe(String id) {
        return grafo.adyacentes(id);
    }
}
