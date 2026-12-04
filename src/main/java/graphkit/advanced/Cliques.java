package graphkit.advanced;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphkit.core.Graph;

public class Cliques<V> {

    private final Graph<V> graph;
    private Map<V, Set<V>> adyacencia;

    public Cliques(Graph<V> graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo.");
        }
        this.graph = graph;
    }

    /** Encuentra todos los cliques maximales con Bron-Kerbosch con pivote. */
    public List<Set<V>> maximalCliques() {
        List<Set<V>> resultado = new ArrayList<>();

        if (graph.vertexCount() == 0) {
            return resultado;
        }

        adyacencia = undirectedAdjacency(graph);
        bronKerbosch(new LinkedHashSet<>(), new LinkedHashSet<>(graph.vertices()),
                new LinkedHashSet<>(), resultado);

        return resultado;
    }

    private void bronKerbosch(Set<V> r, Set<V> p, Set<V> x, List<Set<V>> resultado) {
        if (p.isEmpty() && x.isEmpty()) {
            resultado.add(Collections.unmodifiableSet(new LinkedHashSet<>(r)));
            return;
        }

        Set<V> candidatos = new LinkedHashSet<>(p);
        candidatos.removeAll(adyacencia.get(choosePivot(p, x)));

        for (V v : candidatos) {
            Set<V> vecinos = adyacencia.get(v);

            Set<V> nuevoR = new LinkedHashSet<>(r);
            nuevoR.add(v);

            Set<V> nuevoP = new LinkedHashSet<>(p);
            nuevoP.retainAll(vecinos);

            Set<V> nuevoX = new LinkedHashSet<>(x);
            nuevoX.retainAll(vecinos);

            bronKerbosch(nuevoR, nuevoP, nuevoX, resultado);

            p.remove(v);
            x.add(v);
        }
    }

    /** Elige como pivote el vertice con mas vecinos dentro de P para podar ramas. */
    private V choosePivot(Set<V> p, Set<V> x) {
        Set<V> union = new LinkedHashSet<>(p);
        union.addAll(x);

        V pivote = null;
        int mejor = -1;

        for (V u : union) {
            Set<V> comunes = new LinkedHashSet<>(adyacencia.get(u));
            comunes.retainAll(p);

            if (comunes.size() > mejor) {
                mejor = comunes.size();
                pivote = u;
            }
        }

        return pivote;
    }

    /** Devuelve el clique de mayor tamano (vacio si el grafo no tiene vertices). */
    public Set<V> maximumClique() {
        Set<V> mayor = Collections.emptySet();

        for (Set<V> clique : maximalCliques()) {
            if (clique.size() > mayor.size()) {
                mayor = clique;
            }
        }

        return mayor;
    }

    /** Devuelve el clique maximal de menor tamano. */
    public Set<V> minimumMaximalClique() {
        Set<V> menor = null;

        for (Set<V> clique : maximalCliques()) {
            if (menor == null || clique.size() < menor.size()) {
                menor = clique;
            }
        }

        if (menor == null) {
            return Collections.emptySet();
        }
        return menor;
    }

    public int cliqueNumber() {
        return maximumClique().size();
    }

    /** Arma los vecinos de cada vertice ignorando la direccion de las aristas. */
    static <T> Map<T, Set<T>> undirectedAdjacency(Graph<T> g) {
        Map<T, Set<T>> adyacencia = new LinkedHashMap<>();

        for (T v : g.vertices()) {
            adyacencia.put(v, new LinkedHashSet<>());
        }

        for (T v : g.vertices()) {
            for (T u : g.neighbors(v)) {
                adyacencia.get(v).add(u);
                adyacencia.get(u).add(v);
            }
        }

        return adyacencia;
    }
}
