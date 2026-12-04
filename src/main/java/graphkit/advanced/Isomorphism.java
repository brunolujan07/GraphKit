package graphkit.advanced;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import graphkit.core.Graph;

public class Isomorphism<V> {

    private final Graph<V> graph;

    public Isomorphism(Graph<V> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        this.graph = graph;
    }

    public <U> boolean isIsomorphic(Graph<U> otro) {
        return findIsomorphism(otro) != null;
    }

    /** Descarta rapido por tamanos y grados, y si pasa busca el mapeo; regresa null si no son isomorfos. */
    public <U> Map<V, U> findIsomorphism(Graph<U> otro) {
        if (otro == null) {
            throw new IllegalArgumentException("El otro grafo no puede ser nulo.");
        }

        if (graph.isDirected() != otro.isDirected()
                || graph.vertexCount() != otro.vertexCount()
                || graph.edgeCount() != otro.edgeCount()
                || !degreeSequence(graph).equals(degreeSequence(otro))) {
            return null;
        }

        return new SubgraphMatcher<>(otro).search(graph, true, true);
    }

    public static <T> List<Integer> degreeSequence(Graph<T> g) {
        List<Integer> grados = new ArrayList<>();

        for (T v : g.vertices()) {
            grados.add(g.degree(v));
        }

        Collections.sort(grados, Collections.reverseOrder());
        return grados;
    }
}
