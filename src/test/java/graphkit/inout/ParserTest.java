package graphkit.inout;

import graphkit.core.*;
import graphkit.exceptions.InvalidGraphFormatException;
import java.io.IOException;

public class ParserTest{

    public static void main(String[] args){

        try{

            Graph<String> grafo = GraphParser.fromFile("entrada.txt");

            System.out.println("Grafo importado:");
            System.out.println(grafo);

            System.out.println("Vertices: " + grafo.vertexCount());
            System.out.println("Aristas: " + grafo.edgeCount());

            System.out.println("\nFormato DOT:");
            System.out.println(GraphExporter.toDOT(grafo));

            GraphExporter.toFile(grafo, "importado.dot");

            System.out.println("Archivo exportado correctamente.");
        }
        catch(InvalidGraphFormatException e){

            System.out.println(e.getMessage());
        }
        catch(IOException e){

            System.out.println("Error de archivo: " + e.getMessage());
        }
    }
}