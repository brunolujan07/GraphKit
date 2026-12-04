package graphkit.advanced;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphkit.core.Graph;

public class GraphColoring<V> {

    public static final int MAX_EXACT_VERTICES = 20;

    private final Graph<V> graph;
    private Map<V, Set<V>> adyacencia;

    public GraphColoring(Graph<V> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        this.graph = graph;
    }

    /** Welsh-Powell: recorre los vertices de mayor a menor grado y asigna el menor color libre. */
    public Map<V, Integer> greedyColoring() {
        adyacencia = Cliques.undirectedAdjacency(graph);
        Map<V, Integer> colores = new LinkedHashMap<>();

        for (V v : sortedByDegree()) {
            int c = 0;
            while (!canUse(v, c, colores)) {
                c++;
            }
            colores.put(v, c);
        }

        return colores;
    }

    /** Busca la coloracion con el minimo de colores probando k desde el tamano del clique maximo. */
    public Map<V, Integer> exactColoring() {
        int n = graph.vertexCount();

        if (n > MAX_EXACT_VERTICES) {
            throw new IllegalStateException(
                "El modo exacto solo acepta hasta " + MAX_EXACT_VERTICES + " vertices.");
        }

        Map<V, Integer> voraz = greedyColoring();
        int inicio = new Cliques<>(graph).cliqueNumber();
        List<V> orden = sortedByDegree();

        for (int k = inicio; k < countColors(voraz); k++) {
            Map<V, Integer> colores = new LinkedHashMap<>();

            if (backtrack(orden, 0, k, -1, colores)) {
                return colores;
            }
        }

        return voraz;
    }

    public int chromaticNumber() {
        return countColors(exactColoring());
    }

    public static <T> int countColors(Map<T, Integer> colores) {
        return new HashSet<>(colores.values()).size();
    }

    private boolean backtrack(List<V> orden, int i, int k, int maxUsado, Map<V, Integer> colores) {
        if (i == orden.size()) {
            return true;
        }

        V v = orden.get(i);
        int limite = Math.min(k - 1, maxUsado + 1);

        for (int c = 0; c <= limite; c++) {
            if (canUse(v, c, colores)) {
                colores.put(v, c);

                if (backtrack(orden, i + 1, k, Math.max(maxUsado, c), colores)) {
                    return true;
                }
                colores.remove(v);
            }
        }

        return false;
    }

    private boolean canUse(V v, int color, Map<V, Integer> colores) {
        for (V u : adyacencia.get(v)) {
            Integer colorVecino = colores.get(u);
            if (colorVecino != null && colorVecino == color) {
                return false;
            }
        }
        return true;
    }

    private List<V> sortedByDegree() {
        List<V> orden = new ArrayList<>(graph.vertices());
        orden.sort((a, b) -> adyacencia.get(b).size() - adyacencia.get(a).size());
        return orden;
    }
}
