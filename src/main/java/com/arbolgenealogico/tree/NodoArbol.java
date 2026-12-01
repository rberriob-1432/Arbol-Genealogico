
package com.arbolgenealogico.tree;

import com.arbolgenealogico.model.IntegranteFamilia;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NodoArbol {

    private final IntegranteFamilia member;
    private NodoArbol parent;
    private final List<NodoArbol> children = new ArrayList<>();

    public NodoArbol(IntegranteFamilia member) {
        this.member = Objects.requireNonNull(
                member,
                "El integrante del nodo es obligatorio."
        );
    }

    public IntegranteFamilia getIntegrante() {
        return member;
    }

    public NodoArbol getPadre() {
        return parent;
    }

    public List<NodoArbol> getHijos() {
        return List.copyOf(children);
    }

    void agregarHijo(NodoArbol child) {
        Objects.requireNonNull(child, "El nodo hijo es obligatorio.");

        if (child == this) {
            throw new IllegalArgumentException(
                    "Un nodo no puede ser hijo de sí mismo."
            );
        }

        if (child.parent != null) {
            throw new IllegalArgumentException(
                    "El nodo ya pertenece a otro árbol o progenitor."
            );
        }

        if (children.contains(child)) {
            throw new IllegalArgumentException(
                    "El nodo ya está registrado como hijo."
            );
        }


        NodoArbol current = this;

        while (current != null) {
            if (current == child) {
                throw new IllegalArgumentException(
                        "La operación produciría un ciclo en el árbol."
                );
            }

            current = current.parent;
        }

        child.parent = this;
        children.add(child);
    }

    boolean eliminarHijo(NodoArbol child) {
        if (child == null || !children.contains(child)) {
            return false;
        }

        children.remove(child);
        child.parent = null;

        return true;
    }

    public boolean esHoja() {
        return children.isEmpty();
    }
}
