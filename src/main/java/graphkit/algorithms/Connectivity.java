package graphkit.algorithms;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import graphkit.core.Edge;
import graphkit.core.Graph;

/** Componentes conexas, deteccion de ciclos y orden topologico. */
public final class Connectivity {

    private Connectivity() {
    }

    /**
     * Componentes conexas. En grafos dirigidos se ignora el sentido de las
     * aristas, es decir, son las componentes debilmente conexas.
     *
     * @param grafo grafo a analizar
     * @return un conjunto de vertices por cada componente
     */
    public static <V> List<Set<V>> components(Graph<V> grafo) {
        validar(grafo);

        Map<V, Set<V>> adyacencia = new LinkedHashMap<>();
        for (V v : grafo.vertices()) {
            adyacencia.put(v, new LinkedHashSet<>());
        }
        for (Edge<V> arista : grafo.edges()) {
            adyacencia.get(arista.getSource()).add(arista.getDestination());
            adyacencia.get(arista.getDestination()).add(arista.getSource());
        }

        List<Set<V>> componentes = new ArrayList<>();
        Set<V> visitados = new LinkedHashSet<>();

        for (V inicio : grafo.vertices()) {
            if (!visitados.add(inicio)) {
                continue;
            }

            Set<V> componente = new LinkedHashSet<>();
            Queue<V> cola = new ArrayDeque<>();
            cola.add(inicio);

            while (!cola.isEmpty()) {
                V actual = cola.poll();
                componente.add(actual);

                for (V vecino : adyacencia.get(actual)) {
                    if (visitados.add(vecino)) {
                        cola.add(vecino);
                    }
                }
            }

            componentes.add(Collections.unmodifiableSet(componente));
        }

        return componentes;
    }

    /**
     * Indica si el grafo tiene al menos un ciclo.
     *
     * @param grafo grafo a analizar
     * @return true si hay un ciclo
     */
    public static <V> boolean hasCycle(Graph<V> grafo) {
        validar(grafo);

        if (grafo.isDirected()) {
            return kahn(grafo).size() < grafo.vertexCount();
        }

        //Un bosque tiene exactamente V - C aristas; cualquier arista extra cierra un ciclo
        return grafo.edgeCount() > grafo.vertexCount() - components(grafo).size();
    }

    /**
     * Orden topologico con el algoritmo de Kahn.
     *
     * @param grafo grafo dirigido y sin ciclos
     * @return vertices ordenados: cada arista apunta hacia adelante
     * @throws IllegalArgumentException si el grafo no es dirigido
     * @throws IllegalStateException    si el grafo tiene ciclos
     */
    public static <V> List<V> topologicalSort(Graph<V> grafo) {
        validar(grafo);

        if (!grafo.isDirected()) {
            throw new IllegalArgumentException("El orden topologico requiere un grafo dirigido.");
        }

        List<V> orden = kahn(grafo);

        if (orden.size() < grafo.vertexCount()) {
            throw new IllegalStateException("El grafo tiene ciclos.");
        }

        return Collections.unmodifiableList(orden);
    }

    //Va retirando vertices sin aristas de entrada; los que estan en un ciclo nunca salen
    private static <V> List<V> kahn(Graph<V> grafo) {
        Map<V, Integer> entradas = new HashMap<>();
        for (Edge<V> arista : grafo.edges()) {
            entradas.merge(arista.getDestination(), 1, Integer::sum);
        }

        Queue<V> cola = new ArrayDeque<>();
        for (V v : grafo.vertices()) {
            if (!entradas.containsKey(v)) {
                cola.add(v);
            }
        }

        List<V> orden = new ArrayList<>();

        while (!cola.isEmpty()) {
            V actual = cola.poll();
            orden.add(actual);

            for (V vecino : grafo.neighbors(actual)) {
                if (entradas.merge(vecino, -1, Integer::sum) == 0) {
                    cola.add(vecino);
                }
            }
        }

        return orden;
    }

    private static <V> void validar(Graph<V> grafo) {
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
    }
}
