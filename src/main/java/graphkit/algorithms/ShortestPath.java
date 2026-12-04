package graphkit.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import graphkit.core.Edge;
import graphkit.core.Graph;
import graphkit.exceptions.NegativeWeightException;
import graphkit.exceptions.VertexNotFoundException;

/** Caminos de costo minimo. */
public final class ShortestPath {

    private ShortestPath() {
    }

    /**
     * Algoritmo de Dijkstra con cola de prioridad. En grafos no ponderados
     * cada arista cuesta 1.
     *
     * @param grafo   grafo donde se busca
     * @param origen  vertice inicial
     * @param destino vertice final
     * @return camino de costo minimo; Path#exists() es false si no hay
     * @throws VertexNotFoundException si algun vertice no existe
     * @throws NegativeWeightException si el grafo tiene algun peso negativo
     */
    public static <V> Path<V> dijkstra(Graph<V> grafo, V origen, V destino) {
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        if (!grafo.containsVertex(origen)) {
            throw new VertexNotFoundException(origen);
        }
        if (!grafo.containsVertex(destino)) {
            throw new VertexNotFoundException(destino);
        }

        for (Edge<V> arista : grafo.edges()) {
            if (arista.getWeight() < 0) {
                throw new NegativeWeightException(arista.getWeight());
            }
        }

        Map<V, Double> distancias = new HashMap<>();
        Map<V, V> anteriores = new HashMap<>();
        Set<V> cerrados = new HashSet<>();
        PriorityQueue<Entrada<V>> cola =
                new PriorityQueue<>((a, b) -> Double.compare(a.distancia, b.distancia));

        distancias.put(origen, 0.0);
        cola.add(new Entrada<>(origen, 0.0));

        while (!cola.isEmpty()) {
            V actual = cola.poll().vertice;

            //Saltamos entradas viejas de un vertice ya resuelto
            if (!cerrados.add(actual)) {
                continue;
            }
            if (actual.equals(destino)) {
                break;
            }

            for (V vecino : grafo.neighbors(actual)) {
                double nueva = distancias.get(actual) + grafo.getWeight(actual, vecino);

                if (nueva < distancias.getOrDefault(vecino, Double.POSITIVE_INFINITY)) {
                    distancias.put(vecino, nueva);
                    anteriores.put(vecino, actual);
                    cola.add(new Entrada<>(vecino, nueva));
                }
            }
        }

        if (!distancias.containsKey(destino)) {
            return new Path<>(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        List<V> camino = new ArrayList<>();
        for (V v = destino; v != null; v = anteriores.get(v)) {
            camino.add(v);
        }
        Collections.reverse(camino);

        return new Path<>(camino, distancias.get(destino));
    }

    private static final class Entrada<V> {
        private final V vertice;
        private final double distancia;

        private Entrada(V vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }
    }
}
