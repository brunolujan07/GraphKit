package graphkit.algorithms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import graphkit.core.Graph;
import graphkit.core.GraphFactory;
import graphkit.core.GraphRepresentation;
import graphkit.core.GraphType;
import graphkit.exceptions.NegativeWeightException;
import graphkit.exceptions.VertexNotFoundException;

/** Cada prueba corre con lista y con matriz de adyacencia. */
class AlgorithmsTest {

    private static Graph<String> crear(GraphType tipo, GraphRepresentation r, String... aristas) {
        Graph<String> g = GraphFactory.getInstance().createGraph(tipo, r, true);
        for (String arista : aristas) {
            String[] p = arista.split(" ");
            g.addVertex(p[0]);
            g.addVertex(p[1]);
            g.addEdge(p[0], p[1], Double.parseDouble(p[2]));
        }
        return g;
    }

    @ParameterizedTest
    @EnumSource(GraphRepresentation.class)
    void recorridos(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.UNDIRECTED, r, "A B 1", "A C 1", "B D 1", "C E 1");

        assertEquals(List.of("A", "B", "C", "D", "E"), Traversal.bfs(g, "A"));
        assertEquals(List.of("A", "B", "D", "C", "E"), Traversal.dfs(g, "A"));
        assertThrows(VertexNotFoundException.class, () -> Traversal.bfs(g, "Z"));
        assertThrows(VertexNotFoundException.class, () -> Traversal.dfs(g, "Z"));
    }

    @ParameterizedTest
    @EnumSource(GraphRepresentation.class)
    void dijkstra(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.DIRECTED, r, "A B 10", "A C 1", "C B 2", "B D 1");
        g.addVertex("X");

        Path<String> ruta = ShortestPath.dijkstra(g, "A", "D");
        assertEquals(List.of("A", "C", "B", "D"), ruta.getVertices());
        assertEquals(4.0, ruta.getCost());

        assertEquals(List.of("A"), ShortestPath.dijkstra(g, "A", "A").getVertices());
        assertFalse(ShortestPath.dijkstra(g, "A", "X").exists());
        assertFalse(ShortestPath.dijkstra(g, "D", "A").exists());
        assertThrows(VertexNotFoundException.class, () -> ShortestPath.dijkstra(g, "A", "Z"));

        g.addEdge("D", "X", -1);
        assertThrows(NegativeWeightException.class, () -> ShortestPath.dijkstra(g, "A", "D"));
    }

    @ParameterizedTest
    @EnumSource(GraphRepresentation.class)
    void componentesYCiclos(GraphRepresentation r) {
        Graph<String> arbol = crear(GraphType.UNDIRECTED, r, "A B 1", "A C 1", "D E 1");
        assertEquals(List.of(Set.of("A", "B", "C"), Set.of("D", "E")), Connectivity.components(arbol));
        assertFalse(Connectivity.hasCycle(arbol));

        arbol.addEdge("B", "C");
        assertTrue(Connectivity.hasCycle(arbol));

        Graph<String> rombo = crear(GraphType.DIRECTED, r, "A B 1", "A C 1", "B D 1", "C D 1");
        assertFalse(Connectivity.hasCycle(rombo));
        assertEquals(1, Connectivity.components(rombo).size());

        rombo.addEdge("D", "A");
        assertTrue(Connectivity.hasCycle(rombo));
    }

    @ParameterizedTest
    @EnumSource(GraphRepresentation.class)
    void ordenTopologico(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.DIRECTED, r, "A B 1", "A C 1", "B D 1", "C D 1");
        assertEquals(List.of("A", "B", "C", "D"), Connectivity.topologicalSort(g));

        g.addEdge("D", "A");
        assertThrows(IllegalStateException.class, () -> Connectivity.topologicalSort(g));
        assertThrows(IllegalArgumentException.class,
                () -> Connectivity.topologicalSort(crear(GraphType.UNDIRECTED, r, "A B 1")));
    }
}
