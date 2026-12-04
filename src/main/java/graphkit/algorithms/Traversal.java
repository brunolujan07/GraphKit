package graphkit.algorithms;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import graphkit.core.Graph;
import graphkit.exceptions.VertexNotFoundException;

/**
 * Recorridos sobre cualquier implementacion de Graph. En grafos dirigidos
 * se respeta el sentido de las aristas.
 */
public final class Traversal {

    private Traversal() {
    }

    /**
     * Recorrido en anchura (BFS), nivel por nivel.
     *
     * @param grafo  grafo a recorrer
     * @param inicio vertice de partida
     * @return vertices alcanzables desde el inicio, en orden de visita
     * @throws VertexNotFoundException si el vertice de partida no existe
     */
    public static <V> List<V> bfs(Graph<V> grafo, V inicio) {
        validar(grafo, inicio);

        Set<V> visitados = new LinkedHashSet<>();
        Queue<V> cola = new ArrayDeque<>();

        visitados.add(inicio);
        cola.add(inicio);

        while (!cola.isEmpty()) {
            for (V vecino : grafo.neighbors(cola.poll())) {
                if (visitados.add(vecino)) {
                    cola.add(vecino);
                }
            }
        }

        return Collections.unmodifiableList(new ArrayList<>(visitados));
    }

    /**
     * Recorrido en profundidad (DFS). Usa una pila en lugar de recursion
     * para no desbordar la pila de llamadas en grafos grandes.
     *
     * @param grafo  grafo a recorrer
     * @param inicio vertice de partida
     * @return vertices alcanzables desde el inicio, en orden de visita
     * @throws VertexNotFoundException si el vertice de partida no existe
     */
    public static <V> List<V> dfs(Graph<V> grafo, V inicio) {
        validar(grafo, inicio);

        Set<V> visitados = new LinkedHashSet<>();
        Deque<V> pila = new ArrayDeque<>();
        pila.push(inicio);

        while (!pila.isEmpty()) {
            V actual = pila.pop();

            if (!visitados.add(actual)) {
                continue;
            }

            //Apilamos al reves para visitar primero al primer vecino
            List<V> vecinos = new ArrayList<>(grafo.neighbors(actual));
            Collections.reverse(vecinos);

            for (V vecino : vecinos) {
                if (!visitados.contains(vecino)) {
                    pila.push(vecino);
                }
            }
        }

        return Collections.unmodifiableList(new ArrayList<>(visitados));
    }

    private static <V> void validar(Graph<V> grafo, V inicio) {
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        if (!grafo.containsVertex(inicio)) {
            throw new VertexNotFoundException(inicio);
        }
    }
}
