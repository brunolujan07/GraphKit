package graphkit.advanced;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphkit.core.Graph;

public class EulerianPath<V> {

    private final Graph<V> graph;

    public EulerianPath(Graph<V> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        this.graph = graph;
    }

    /** Teorema de Euler: conexo y con 0 o 2 vertices impares (en dirigidos, balance de entrada/salida). */
    public boolean hasEulerianPath() {
        if (graph.vertexCount() == 0 || !isConnected()) {
            return false;
        }

        if (graph.isDirected()) {
            int inicios = 0;
            int finales = 0;

            for (V v : graph.vertices()) {
                int diferencia = graph.outDegree(v) - graph.inDegree(v);

                if (diferencia == 1) {
                    inicios++;
                } else if (diferencia == -1) {
                    finales++;
                } else if (diferencia != 0) {
                    return false;
                }
            }

            return (inicios == 0 && finales == 0) || (inicios == 1 && finales == 1);
        }

        int impares = countOddVertices();
        return impares == 0 || impares == 2;
    }

    /** Un circuito existe si hay camino y ademas todos los grados estan balanceados. */
    public boolean hasEulerianCircuit() {
        if (!hasEulerianPath()) {
            return false;
        }

        if (graph.isDirected()) {
            for (V v : graph.vertices()) {
                if (graph.outDegree(v) != graph.inDegree(v)) {
                    return false;
                }
            }
            return true;
        }

        return countOddVertices() == 0;
    }

    /** Construye el recorrido con Hierholzer; regresa lista vacia si no existe. */
    public List<V> findPath() {
        if (!hasEulerianPath()) {
            return Collections.emptyList();
        }

        Map<V, Set<V>> pendientes = new LinkedHashMap<>();
        for (V v : graph.vertices()) {
            pendientes.put(v, new LinkedHashSet<>(graph.neighbors(v)));
        }

        Deque<V> pila = new ArrayDeque<>();
        List<V> camino = new ArrayList<>();
        pila.push(startVertex());

        while (!pila.isEmpty()) {
            V actual = pila.peek();
            Set<V> salidas = pendientes.get(actual);

            if (salidas.isEmpty()) {
                camino.add(pila.pop());
            } else {
                V siguiente = salidas.iterator().next();
                salidas.remove(siguiente);

                if (!graph.isDirected()) {
                    pendientes.get(siguiente).remove(actual);
                }
                pila.push(siguiente);
            }
        }

        Collections.reverse(camino);
        return Collections.unmodifiableList(camino);
    }

    private int countOddVertices() {
        int impares = 0;
        for (V v : graph.vertices()) {
            if (graph.degree(v) % 2 != 0) {
                impares++;
            }
        }
        return impares;
    }

    private V startVertex() {
        V primeroConAristas = null;

        for (V v : graph.vertices()) {
            if (graph.isDirected() && graph.outDegree(v) - graph.inDegree(v) == 1) {
                return v;
            }
            if (!graph.isDirected() && graph.degree(v) % 2 != 0) {
                return v;
            }
            if (primeroConAristas == null && graph.outDegree(v) > 0) {
                primeroConAristas = v;
            }
        }

        if (primeroConAristas != null) {
            return primeroConAristas;
        }
        return graph.vertices().iterator().next();
    }

    /** Revisa que todos los vertices con aristas queden en una misma componente. */
    private boolean isConnected() {
        Map<V, Set<V>> adyacencia = Cliques.undirectedAdjacency(graph);
        V inicio = null;

        for (V v : graph.vertices()) {
            if (!adyacencia.get(v).isEmpty()) {
                inicio = v;
                break;
            }
        }

        if (inicio == null) {
            return true;
        }

        Set<V> visitados = new HashSet<>();
        Deque<V> cola = new ArrayDeque<>();
        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty()) {
            V actual = cola.poll();
            for (V vecino : adyacencia.get(actual)) {
                if (visitados.add(vecino)) {
                    cola.add(vecino);
                }
            }
        }

        for (V v : graph.vertices()) {
            if (!adyacencia.get(v).isEmpty() && !visitados.contains(v)) {
                return false;
            }
        }
        return true;
    }
}
