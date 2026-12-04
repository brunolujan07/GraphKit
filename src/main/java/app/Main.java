package app;
import graphkit.core.*;
import graphkit.inout.*;
import graphkit.algorithms.*;
import graphkit.advanced.*;
import graphkit.exceptions.InvalidGraphFormatException;
import java.io.IOException;
import java.util.List;

/**
 * Aplicacion de demostracion de GraphKit. Utilizamos la API publica
 * para importar, construir, analizar y exportar distintos grafos,
 * sin depender de las estructuras internas de la libreria.
 */
public class Main {

    public static void main(String[] args) {
        String ruta = args.length > 0 ? args[0] : "entrada.txt";

        try {
            demostrarCore(ruta);

            // Grafo de ejemplo: triangulo con una arista adicional.
            Graph<String> grafo = GraphParser.fromString("""
                tipo: no-dirigido
                ponderado: si
                A B 5
                A C 2
                B C 3
                C D 7
                """);

            demostrarBasicos(grafo);
            demostrarAvanzados(grafo);
            GraphExporter.toFile(grafo, "grafo.dot");
            System.out.println("\nArchivos generados: importado.dot y grafo.dot");
        }
        catch (IOException | InvalidGraphFormatException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        }
    }

    // Importamos el mismo grafo en ambas representaciones y mostramos su contenido.
    private static void demostrarCore(String ruta)
            throws IOException, InvalidGraphFormatException {
        System.out.println("=== GRAPHKIT: IMPORTACION Y NUCLEO ===");
        Graph<String> lista = GraphParser.fromFile(ruta,
                GraphRepresentation.ADJACENCY_LIST);
        Graph<String> matriz = GraphParser.fromFile(ruta,
                GraphRepresentation.ADJACENCY_MATRIX);

        System.out.println("Vertices: " + lista.vertexCount());
        System.out.println("Aristas: " + lista.edgeCount());
        System.out.println("Representaciones iguales: " + lista.equals(matriz));
        System.out.println("Copia igual al original: " + lista.equals(lista.clone()));
        System.out.println("\nLista de adyacencia:\n" + GraphExporter.toAdjacencyList(lista));
        System.out.println("Matriz de adyacencia:\n" + GraphExporter.toAdjacencyMatrix(matriz));
        System.out.println("Formato DOT:\n" + GraphExporter.toDOT(lista));
        GraphExporter.toFile(lista, "importado.dot");
    }

    // Ejecutamos recorridos, caminos minimos, conectividad y orden topologico.
    private static void demostrarBasicos(Graph<String> grafo)
            throws InvalidGraphFormatException {
        System.out.println("\n=== ALGORITMOS BASICOS (A, B, C, D) ===");
        System.out.println("BFS desde A: " + Traversal.bfs(grafo, "A"));
        System.out.println("DFS desde A: " + Traversal.dfs(grafo, "A"));
        System.out.println("Dijkstra A-D: " + ShortestPath.dijkstra(grafo, "A", "D"));
        System.out.println("Componentes: " + Connectivity.components(grafo));
        System.out.println("Tiene ciclos: " + Connectivity.hasCycle(grafo));

        // El orden topologico requiere un grafo dirigido sin ciclos.
        Graph<String> tareas = GraphParser.fromString("""
            tipo: dirigido
            ponderado: no
            Diseno Desarrollo
            Desarrollo Pruebas
            Pruebas Entrega
            """);
        System.out.println("Orden topologico: " + Connectivity.topologicalSort(tareas));
    }

    // Mostramos los algoritmos avanzados sobre grafos pequenos de ejemplo.
    private static void demostrarAvanzados(Graph<String> grafo)
            throws InvalidGraphFormatException {
        System.out.println("\n=== ALGORITMOS AVANZADOS ===");
        Cliques<String> cliques = new Cliques<>(grafo);
        System.out.println("Cliques maximales: " + cliques.maximalCliques());
        System.out.println("Clique maximo: " + cliques.maximumClique());
        System.out.println("Clique maximal minimo: " + cliques.minimumMaximalClique());

        GraphColoring<String> coloracion = new GraphColoring<>(grafo);
        System.out.println("Coloracion voraz: " + coloracion.greedyColoring());
        System.out.println("Coloracion exacta: " + coloracion.exactColoring());
        System.out.println("Numero cromatico: " + coloracion.chromaticNumber());

        Graph<String> otro = GraphParser.fromString("""
            tipo: no-dirigido
            ponderado: si
            X Y 5
            X Z 2
            Y Z 3
            Z W 7
            """);
        Isomorphism<String> iso = new Isomorphism<>(grafo);
        System.out.println("Isomorfismo con X,Y,Z,W: " + iso.isIsomorphic(otro));
        System.out.println("Mapeo: " + iso.findIsomorphism(otro));

        Graph<String> patron = GraphFactory.getInstance().createGraph(
                GraphType.UNDIRECTED, GraphRepresentation.ADJACENCY_LIST, false);
        patron.addVertex("P");
        patron.addVertex("Q");
        patron.addVertex("R");
        patron.addEdge("P", "Q");
        patron.addEdge("Q", "R");
        SubgraphMatcher<String> subgrafos = new SubgraphMatcher<>(grafo);
        System.out.println("Contiene el camino P-Q-R: " + subgrafos.isSubgraph(patron));
        System.out.println("Contiene un camino inducido: " + subgrafos.isInducedSubgraph(patron));

        EulerianPath<String> euler = new EulerianPath<>(grafo);
        System.out.println("Camino euleriano: " + euler.hasEulerianPath());
        System.out.println("Circuito euleriano: " + euler.hasEulerianCircuit());
        System.out.println("Recorrido euleriano: " + euler.findPath());

        List<Integer> grados = List.of(3, 3, 2, 2, 2);
        System.out.println("Secuencia " + grados + " graficable: " + HavelHakimi.isGraphical(grados));
        System.out.println("Grafo construido con Havel-Hakimi:\n" + HavelHakimi.buildGraph(grados));
    }
}