
package com.arbolgenealogico.tree;

import com.arbolgenealogico.model.IntegranteFamilia;

import java.util.*;

public class ArbolGenealogico {

    private final NodoArbol root;
    private final Map<String, NodoArbol> index = new LinkedHashMap<>();

    public ArbolGenealogico(IntegranteFamilia rootMember) {
        Objects.requireNonNull(
                rootMember,
                "El integrante raíz es obligatorio."
        );

        root = new NodoArbol(rootMember);
        index.put(normalizar(rootMember.getId()), root);
    }

    public IntegranteFamilia getRaiz() {
        return root.getIntegrante();
    }

    public boolean contiene(String id) {
        return index.containsKey(normalizar(id));
    }

    public IntegranteFamilia buscar(String id) {
        NodoArbol node = index.get(normalizar(id));

        return node == null ? null : node.getIntegrante();
    }

    public void agregar(IntegranteFamilia member, String parentId) {
        Objects.requireNonNull(
                member,
                "El integrante que se desea agregar es obligatorio."
        );

        String id = normalizar(member.getId());
        String normalizedParentId = normalizar(parentId);

        if (index.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Ya existe un integrante con ese ID."
            );
        }

        NodoArbol parent = index.get(normalizedParentId);

        if (parent == null) {
            throw new IllegalArgumentException(
                    "No existe el progenitor indicado."
            );
        }

        NodoArbol node = new NodoArbol(member);

        // Primero se modifica la estructura del árbol.
        parent.agregarHijo(node);

        // Después se registra el nodo en el índice.
        index.put(id, node);
    }

    public void actualizarDatos(String id, String name, int year) {
        NodoArbol node = exigirIntegrante(id);

        node.getIntegrante().actualizarDatos(name, year);
    }

    public void eliminarHoja(String id) {
        String normalizedId = normalizar(id);
        NodoArbol node = exigirIntegrante(normalizedId);

        if (node == root) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la raíz."
            );
        }

        if (!node.esHoja()) {
            throw new IllegalArgumentException(
                    "No se puede eliminar: el integrante tiene descendientes."
            );
        }

        NodoArbol parent = node.getPadre();

        if (parent == null || !parent.eliminarHijo(node)) {
            throw new IllegalStateException(
                    "No fue posible desvincular el integrante de su progenitor."
            );
        }

        // Se elimina del índice únicamente después de desvincularlo.
        index.remove(normalizedId);
    }

    public List<IntegranteFamilia> hijosDe(String id) {
        return exigirIntegrante(id)
                .getHijos()
                .stream()
                .map(NodoArbol::getIntegrante)
                .toList();
    }

    public IntegranteFamilia padreDe(String id) {
        NodoArbol parent = exigirIntegrante(id).getPadre();

        return parent == null ? null : parent.getIntegrante();
    }

    public int nivelDe(String id) {
        int level = 0;
        NodoArbol node = exigirIntegrante(id);

        while (node.getPadre() != null) {
            level++;
            node = node.getPadre();
        }

        return level;
    }

    public int altura() {
        return altura(root);
    }

    public int alturaDe(String id) {
        return altura(exigirIntegrante(id));
    }

    private int altura(NodoArbol node) {
        int max = 0;

        for (NodoArbol child : node.getHijos()) {
            max = Math.max(max, 1 + altura(child));
        }

        return max;
    }

    public List<IntegranteFamilia> recorridoProfundidad() {
        List<IntegranteFamilia> result = new ArrayList<>();

        dfs(root, result);

        return result;
    }

    private void dfs(
            NodoArbol node,
            List<IntegranteFamilia> result
    ) {
        result.add(node.getIntegrante());

        for (NodoArbol child : node.getHijos()) {
            dfs(child, result);
        }
    }

    public List<IntegranteFamilia> recorridoAnchura() {
        List<IntegranteFamilia> result = new ArrayList<>();
        Queue<NodoArbol> queue = new ArrayDeque<>();

        queue.add(root);

        while (!queue.isEmpty()) {
            NodoArbol node = queue.remove();

            result.add(node.getIntegrante());
            queue.addAll(node.getHijos());
        }

        return result;
    }

    public String representar() {
        StringBuilder builder = new StringBuilder();

        representar(root, "", true, builder);

        return builder.toString();
    }

    private void representar(
            NodoArbol node,
            String prefix,
            boolean last,
            StringBuilder builder
    ) {
        builder.append(prefix)
                .append(last ? "└── " : "├── ")
                .append(node.getIntegrante())
                .append('\n');

        List<NodoArbol> children = node.getHijos();

        for (int i = 0; i < children.size(); i++) {
            representar(
                    children.get(i),
                    prefix + (last ? "    " : "│   "),
                    i == children.size() - 1,
                    builder
            );
        }
    }

    public Collection<IntegranteFamilia> integrantes() {
        return index.values()
                .stream()
                .map(NodoArbol::getIntegrante)
                .toList();
    }

    private NodoArbol exigirIntegrante(String id) {
        NodoArbol node = index.get(normalizar(id));

        if (node == null) {
            throw new IllegalArgumentException(
                    "No existe el integrante " + id + "."
            );
        }

        return node;
    }

    private String normalizar(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }
}
