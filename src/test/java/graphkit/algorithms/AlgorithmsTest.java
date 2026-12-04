package graphkit.algorithms;

import java.util.List;
import java.util.Set;

import graphkit.core.Graph;
import graphkit.core.GraphFactory;
import graphkit.core.GraphRepresentation;
import graphkit.core.GraphType;
import graphkit.exceptions.NegativeWeightException;
import graphkit.exceptions.VertexNotFoundException;

/**
 * Clase de prueba en la que verificamos los recorridos, caminos minimos,
 * componentes conexas, ciclos y ordenamiento topologico utilizando las
 * dos representaciones del grafo, sin dependencias externas.
 */
public class AlgorithmsTest {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        for (GraphRepresentation r : GraphRepresentation.values()) {
            System.out.println("\n=== " + r + " ===");
            recorridos(r);
            dijkstra(r);
            componentesYCiclos(r);
            ordenTopologico(r);
        }

        System.out.println("\nAprobadas: " + aprobadas + " | Fallidas: " + fallidas);

        if (fallidas > 0) {
            throw new AssertionError("Hay pruebas fallidas.");
        }
    }

    // Contabilizamos e imprimimos el resultado de cada comprobacion.
    private static void comprobar(boolean condicion, String mensaje) {
        if (condicion) {
            aprobadas++;
            System.out.println("OK    " + mensaje);
        } else {
            fallidas++;
            System.out.println("ERROR " + mensaje);
        }
    }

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

    private static void recorridos(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.UNDIRECTED, r, "A B 1", "A C 1", "B D 1", "C E 1");

        comprobar(List.of("A", "B", "C", "D", "E").equals(Traversal.bfs(g, "A")), "BFS");
        comprobar(List.of("A", "B", "D", "C", "E").equals(Traversal.dfs(g, "A")), "DFS");

        try {
            Traversal.bfs(g, "Z");
            comprobar(false, "BFS rechaza un vertice inexistente");
        } catch (VertexNotFoundException e) {
            comprobar(true, "BFS rechaza un vertice inexistente");
        }

        try {
            Traversal.dfs(g, "Z");
            comprobar(false, "DFS rechaza un vertice inexistente");
        } catch (VertexNotFoundException e) {
            comprobar(true, "DFS rechaza un vertice inexistente");
        }
    }

    private static void dijkstra(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.DIRECTED, r, "A B 10", "A C 1", "C B 2", "B D 1");
        g.addVertex("X");

        Path<String> ruta = ShortestPath.dijkstra(g, "A", "D");
        comprobar(List.of("A", "C", "B", "D").equals(ruta.getVertices()), "Dijkstra: camino minimo");
        comprobar(Double.compare(4.0, ruta.getCost()) == 0, "Dijkstra: costo minimo");
        comprobar(List.of("A").equals(ShortestPath.dijkstra(g, "A", "A").getVertices()), "Dijkstra: origen igual al destino");
        comprobar(!ShortestPath.dijkstra(g, "A", "X").exists(), "Dijkstra: vertice aislado");
        comprobar(!ShortestPath.dijkstra(g, "D", "A").exists(), "Dijkstra: respeta la direccion");

        try {
            ShortestPath.dijkstra(g, "A", "Z");
            comprobar(false, "Dijkstra rechaza un vertice inexistente");
        } catch (VertexNotFoundException e) {
            comprobar(true, "Dijkstra rechaza un vertice inexistente");
        }

        g.addEdge("D", "X", -1);
        try {
            ShortestPath.dijkstra(g, "A", "D");
            comprobar(false, "Dijkstra rechaza pesos negativos");
        } catch (NegativeWeightException e) {
            comprobar(true, "Dijkstra rechaza pesos negativos");
        }
    }

    private static void componentesYCiclos(GraphRepresentation r) {
        Graph<String> arbol = crear(GraphType.UNDIRECTED, r, "A B 1", "A C 1", "D E 1");
        comprobar(List.of(Set.of("A", "B", "C"), Set.of("D", "E")).equals(Connectivity.components(arbol)), "Componentes no dirigidas");
        comprobar(!Connectivity.hasCycle(arbol), "Bosque sin ciclos");

        arbol.addEdge("B", "C");
        comprobar(Connectivity.hasCycle(arbol), "Ciclo no dirigido");

        Graph<String> rombo = crear(GraphType.DIRECTED, r, "A B 1", "A C 1", "B D 1", "C D 1");
        comprobar(!Connectivity.hasCycle(rombo), "Grafo dirigido sin ciclos");
        comprobar(Connectivity.components(rombo).size() == 1, "Componente debilmente conexa");

        rombo.addEdge("D", "A");
        comprobar(Connectivity.hasCycle(rombo), "Ciclo dirigido");
    }

    private static void ordenTopologico(GraphRepresentation r) {
        Graph<String> g = crear(GraphType.DIRECTED, r, "A B 1", "A C 1", "B D 1", "C D 1");
        comprobar(List.of("A", "B", "C", "D").equals(Connectivity.topologicalSort(g)), "Orden topologico");

        g.addEdge("D", "A");
        try {
            Connectivity.topologicalSort(g);
            comprobar(false, "Orden topologico rechaza ciclos");
        } catch (IllegalStateException e) {
            comprobar(true, "Orden topologico rechaza ciclos");
        }

        try {
            Connectivity.topologicalSort(crear(GraphType.UNDIRECTED, r, "A B 1"));
            comprobar(false, "Orden topologico rechaza grafos no dirigidos");
        } catch (IllegalArgumentException e) {
            comprobar(true, "Orden topologico rechaza grafos no dirigidos");
        }
    }
}
