
package graphkit.inout;

import graphkit.core.*;
import java.io.IOException;

public class ExporterTest{

    public static void main(String[] args){

        Graph<String> grafo =
            new AdjacencyListGraph<>(false, true);

        grafo.addVertex("A");
        grafo.addVertex("B");
        grafo.addVertex("C");
        grafo.addVertex("D");

        grafo.addEdge("A", "B", 5);
        grafo.addEdge("A", "C", 2);
        grafo.addEdge("B", "C", 3);
        grafo.addEdge("C", "D", 7);

        System.out.println("Formato DOT:");
        System.out.println(GraphExporter.toDOT(grafo));

        System.out.println("\nLista de adyacencia:");
        System.out.println(GraphExporter.toAdjacencyList(grafo));

        System.out.println("\nMatriz de adyacencia:");
        System.out.println(GraphExporter.toAdjacencyMatrix(grafo));

        try{

            GraphExporter.toFile(grafo, "grafo.dot");

            System.out.println("Archivo generado correctamente.");

        }
        catch(IOException e){

            System.out.println(e.getMessage());
        }
    }
}
