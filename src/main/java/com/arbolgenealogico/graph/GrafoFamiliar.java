
package com.arbolgenealogico.graph;

import com.arbolgenealogico.model.TipoVinculo;
import com.arbolgenealogico.model.Vinculo;

import java.util.*;

public class GrafoFamiliar {

    private final Map<String, List<Vinculo>> adjacency = new LinkedHashMap<>();

    public void agregarVertice(String id) {
        String key = normalizar(id);
        adjacency.putIfAbsent(key, new ArrayList<>());
    }

    public void eliminarVertice(String id) {
        String key = normalizar(id);

        exigirVertice(key);

        for (List<Vinculo> edges : adjacency.values()) {
            edges.removeIf(edge -> edge.idIntegrante().equals(key));
        }

        adjacency.remove(key);
    }

    public void agregarVinculo(String a, String b, TipoVinculo type) {
        String x = normalizar(a);
        String y = normalizar(b);

        if (x.equals(y)) {
            throw new IllegalArgumentException(
                    "No se permiten relaciones de una persona consigo misma."
            );
        }

        Objects.requireNonNull(
                type,
                "El tipo de vínculo es obligatorio."
        );

        exigirVertice(x);
        exigirVertice(y);

        if (buscarArista(x, y) != null) {
            throw new IllegalArgumentException(
                    "Ya existe una relación entre esos integrantes."
            );
        }

        adjacency.get(x).add(new Vinculo(y, type));
        adjacency.get(y).add(new Vinculo(x, type));
    }

    public void eliminarVinculo(String a, String b) {
        String x = normalizar(a);
        String y = normalizar(b);

        exigirVertice(x);
        exigirVertice(y);

        boolean existePrimeraDireccion = buscarArista(x, y) != null;
        boolean existeSegundaDireccion = buscarArista(y, x) != null;

        if (!existePrimeraDireccion || !existeSegundaDireccion) {
            throw new IllegalArgumentException(
                    "No existe esa relación o el grafo está inconsistente."
            );
        }

        adjacency.get(x).removeIf(
                edge -> edge.idIntegrante().equals(y)
        );

        adjacency.get(y).removeIf(
                edge -> edge.idIntegrante().equals(x)
        );
    }

    public List<Vinculo> adyacentes(String id) {
        String key = normalizar(id);

        exigirVertice(key);

        return List.copyOf(adjacency.get(key));
    }

    public boolean estanConectadosDirectamente(String a, String b) {
        String x = normalizar(a);
        String y = normalizar(b);

        exigirVertice(x);
        exigirVertice(y);

        return buscarArista(x, y) != null;
    }

    public int grado(String id) {
        return adyacentes(id).size();
    }

    public int cantidadVertices() {
        return adjacency.size();
    }

    public int cantidadAristas() {
        return adjacency.values()
                .stream()
                .mapToInt(List::size)
                .sum() / 2;
    }

    public List<String> recorridoAnchura(String start) {
        String s = normalizar(start);

        exigirVertice(s);

        List<String> order = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new ArrayDeque<>();

        queue.add(s);
        visited.add(s);

        while (!queue.isEmpty()) {
            String current = queue.remove();

            order.add(current);

            for (Vinculo edge : adjacency.get(current)) {
                String next = edge.idIntegrante();

                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }

        return order;
    }

    public List<String> recorridoProfundidad(String start) {
        String s = normalizar(start);

        exigirVertice(s);

        List<String> order = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Deque<String> stack = new ArrayDeque<>();

        stack.push(s);

        while (!stack.isEmpty()) {
            String current = stack.pop();

            if (!visited.add(current)) {
                continue;
            }

            order.add(current);

            List<Vinculo> edges = adjacency.get(current);

            // Se insertan en orden inverso para conservar
            // el orden del recorrido DFS original.
            for (int i = edges.size() - 1; i >= 0; i--) {
                String next = edges.get(i).idIntegrante();

                if (!visited.contains(next)) {
                    stack.push(next);
                }
            }
        }

        return order;
    }

    public List<String> caminoMasCorto(
            String origin,
            String destination
    ) {
        String start = normalizar(origin);
        String end = normalizar(destination);

        exigirVertice(start);
        exigirVertice(end);

        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.remove();

            if (current.equals(end)) {
                break;
            }

            for (Vinculo edge : adjacency.get(current)) {
                String next = edge.idIntegrante();

                if (visited.add(next)) {
                    previous.put(next, current);
                    queue.add(next);
                }
            }
        }

        if (!visited.contains(end)) {
            return List.of();
        }

        LinkedList<String> path = new LinkedList<>();

        for (String at = end; at != null; at = previous.get(at)) {
            path.addFirst(at);
        }

        return path;
    }

    public Map<String, List<Vinculo>> obtenerCopiaAdyacencia() {
        Map<String, List<Vinculo>> copy = new LinkedHashMap<>();

        adjacency.forEach(
                (key, value) -> copy.put(key, List.copyOf(value))
        );

        return Collections.unmodifiableMap(copy);
    }

    private Vinculo buscarArista(String a, String b) {
        return adjacency.get(a)
                .stream()
                .filter(edge -> edge.idIntegrante().equals(b))
                .findFirst()
                .orElse(null);
    }

    private void exigirVertice(String id) {
        if (!adjacency.containsKey(id)) {
            throw new IllegalArgumentException(
                    "No existe el integrante " + id
                            + " en la red de relaciones."
            );
        }
    }

    private String normalizar(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador del integrante es obligatorio."
            );
        }

        return id.trim().toUpperCase();
    }
}
