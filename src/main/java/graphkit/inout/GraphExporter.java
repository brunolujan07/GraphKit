package graphkit.inout;

import graphkit.core.Graph;
import graphkit.core.Edge;

import java.util.Map;
import java.util.LinkedHashMap;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;


/**
    Clase encargada de exportar los grafos de nuestra libreria
    a distintos formatos de texto, incluyendo listas y matrices
    de adyacencia, asi como el formato DOT para su visualizacion
    mediante Graphviz. Tambien permite guardar el resultado en archivos.
 */
public final class GraphExporter{

    private GraphExporter(){
    }

    //Convertir un grafo a formato DOT

    public static <V> String toDOT(Graph<V> grafo){

        StringBuilder resultado = new StringBuilder();

        String conexion;

        if(grafo.isDirected()){
            resultado.append("digraph GraphKit {\n");
            conexion = " -> ";
        }
        else{
            resultado.append("graph GraphKit {\n");
            conexion = " -- ";
        }

        //Configuracion visual

        resultado.append("    node [shape=circle, style=filled, fillcolor=lightblue];\n");

        //Asignamos un identificador a cada vertice

        Map<V, String> identificadores = new LinkedHashMap<>();

        int contador = 0;

        for(V vertex : grafo.vertices()){

            String id = "v" + contador++;

            identificadores.put(vertex, id);

            resultado.append("    ")
                     .append(id)
                     .append(" [label=\"")
                     .append(escape(vertex.toString()))
                     .append("\"];\n");
        }

        //Agregamos las aristas

        for(Edge<V> arista : grafo.edges()){

            resultado.append("    ")
                     .append(identificadores.get(arista.getSource()))
                     .append(conexion)
                     .append(identificadores.get(arista.getDestination()));

            if(grafo.isWeighted()){

                resultado.append(" [label=\"")
                         .append(arista.getWeight())
                         .append("\"]");
            }

            resultado.append(";\n");
        }

        resultado.append("}");

        return resultado.toString();
    }

    //Evitar conflictos con caracteres especiales en DOT

    private static String escape(String texto){

        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\r", "\\r")
                    .replace("\n", "\\n");
    }

    //Exportar como lista de adyacencia

    public static <V> String toAdjacencyList(Graph<V> grafo){

        return grafo.toString();
    }

    //Exportar como matriz de adyacencia

    public static <V> String toAdjacencyMatrix(Graph<V> grafo){

        StringBuilder resultado = new StringBuilder();

        resultado.append("\t");

        for(V vertex : grafo.vertices()){
            resultado.append(vertex).append("\t");
        }

        resultado.append("\n");

        for(V origen : grafo.vertices()){

            resultado.append(origen).append("\t");

            for(V destino : grafo.vertices()){

                if(grafo.containsEdge(origen, destino)){

                    if(grafo.isWeighted()){
                        resultado.append(grafo.getWeight(origen, destino));
                    }
                    else{
                        resultado.append("1");
                    }
                }
                else{
                    resultado.append("-");
                }

                resultado.append("\t");
            }

            resultado.append("\n");
        }

        return resultado.toString();
    }

    //Guardar el grafo en un archivo DOT

    public static <V> void toFile(Graph<V> grafo, String ruta)
            throws IOException{

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(ruta))){

            writer.write(toDOT(grafo));
        }
    }

}
