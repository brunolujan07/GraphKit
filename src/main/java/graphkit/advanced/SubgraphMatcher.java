package graphkit.advanced;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphkit.core.Graph;

public class SubgraphMatcher<V> {

    private final Graph<V> graph;

    public SubgraphMatcher(Graph<V> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        this.graph = graph;
    }

    public <U> boolean isSubgraph(Graph<U> patron) {
        return findSubgraph(patron, false) != null;
    }

    public <U> boolean isInducedSubgraph(Graph<U> patron) {
        return findSubgraph(patron, true) != null;
    }

    /** Busca como meter el patron dentro del grafo; regresa el mapeo o null si no se puede. */
    public <U> Map<U, V> findSubgraph(Graph<U> patron, boolean induced) {
        return search(patron, induced, false);
    }

    <U> Map<U, V> search(Graph<U> patron, boolean induced, boolean gradosIguales) {
        if (patron == null) {
            throw new IllegalArgumentException("El patron no puede ser nulo.");
        }

        if (patron.isDirected() != graph.isDirected()
                || patron.vertexCount() > graph.vertexCount()
                || patron.edgeCount() > graph.edgeCount()) {
            return null;
        }

        List<U> orden = new ArrayList<>(patron.vertices());
        orden.sort((a, b) -> patron.degree(b) - patron.degree(a));

        Map<U, V> mapeo = new LinkedHashMap<>();
        Set<V> usados = new HashSet<>();

        if (backtrack(patron, orden, 0, mapeo, usados, induced, gradosIguales)) {
            return mapeo;
        }
        return null;
    }

    private <U> boolean backtrack(Graph<U> patron, List<U> orden, int i, Map<U, V> mapeo,
                                  Set<V> usados, boolean induced, boolean gradosIguales) {
        if (i == orden.size()) {
            return true;
        }

        U u = orden.get(i);

        for (V v : graph.vertices()) {
            if (usados.contains(v) || !degreeFits(patron, u, v, gradosIguales)
                    || !consistent(patron, u, v, mapeo, induced)) {
                continue;
            }

            mapeo.put(u, v);
            usados.add(v);

            if (backtrack(patron, orden, i + 1, mapeo, usados, induced, gradosIguales)) {
                return true;
            }

            mapeo.remove(u);
            usados.remove(v);
        }

        return false;
    }

    /** Poda: el vertice del grafo debe tener al menos el grado del vertice del patron. */
    private <U> boolean degreeFits(Graph<U> patron, U u, V v, boolean gradosIguales) {
        if (gradosIguales) {
            return patron.inDegree(u) == graph.inDegree(v)
                    && patron.outDegree(u) == graph.outDegree(v);
        }
        return graph.inDegree(v) >= patron.inDegree(u)
                && graph.outDegree(v) >= patron.outDegree(u);
    }

    /** Revisa que las aristas entre u y los vertices ya mapeados se conserven. */
    private <U> boolean consistent(Graph<U> patron, U u, V v, Map<U, V> mapeo, boolean induced) {
        for (Map.Entry<U, V> par : mapeo.entrySet()) {
            U w = par.getKey();
            V x = par.getValue();

            if (!edgeMatches(patron.containsEdge(u, w), graph.containsEdge(v, x), induced)
                    || !edgeMatches(patron.containsEdge(w, u), graph.containsEdge(x, v), induced)) {
                return false;
            }
        }
        return true;
    }

    private boolean edgeMatches(boolean enPatron, boolean enGrafo, boolean induced) {
        if (induced) {
            return enPatron == enGrafo;
        }
        return !enPatron || enGrafo;
    }
}
