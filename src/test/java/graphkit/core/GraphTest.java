
package graphkit.core;

public class GraphTest {

    public static void main(String[] args){

        Graph<String> grafo1 =
            new AdjacencyListGraph<>(false, true);

        Graph<String> grafo2 =
            new AdjacencyMatrixGraph<>(false, true);

        probarGrafo(grafo1);
        probarGrafo(grafo2);


        System.out.println("Grafos iguales: " 
            + grafo1.equals(grafo2));

        Graph<String> copia = grafo1.clone();

        copia.removeEdge("A", "B");

        System.out.println("Aristas del original: " 
            + grafo1.edgeCount());

        System.out.println("Aristas de la copia: " 
            + copia.edgeCount());
    }

    public static void probarGrafo(Graph<String> grafo){

        grafo.addVertex("A");
        grafo.addVertex("B");
        grafo.addVertex("C");

        grafo.addEdge("A", "B", 5);
        grafo.addEdge("A", "C", 2);
        grafo.addEdge("B", "C", 3);

        System.out.println(grafo.getRepresentation());
        System.out.println(grafo);

        System.out.println("Vertices: " + grafo.vertexCount());
        System.out.println("Aristas: " + grafo.edgeCount());
        System.out.println("Grado de A: " + grafo.degree("A"));
        System.out.println("Vecinos de A: " + grafo.neighbors("A"));
        System.out.println();
    }

}
