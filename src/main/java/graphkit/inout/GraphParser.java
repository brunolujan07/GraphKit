package graphkit.inout;

import graphkit.core.*;
import graphkit.exceptions.InvalidGraphFormatException;

import java.io.BufferedReader;
import java.io.StringReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;


/**
    Clase encargada de interpretar archivos y cadenas de texto
    para construir grafos automaticamente mediante GraphFactory.
    Durante la lectura identificamos las caracteristicas del grafo,
    sus vertices, aristas y pesos, validando que el formato sea correcto
    mediante el uso de excepciones personalizadas.
 */
public final class GraphParser{

    private GraphParser(){
    }

    //Leer un grafo desde un archivo

    public static Graph<String> fromFile(String ruta)
            throws IOException, InvalidGraphFormatException{

        return fromFile(ruta, GraphRepresentation.ADJACENCY_LIST);
    }

    public static Graph<String> fromFile(String ruta,
                                        GraphRepresentation representacion)
            throws IOException, InvalidGraphFormatException{

        try(BufferedReader reader = Files.newBufferedReader(Path.of(ruta))){

            return parse(reader, representacion);
        }
    }

    //Leer un grafo desde una cadena de texto

    public static Graph<String> fromString(String texto)
            throws InvalidGraphFormatException{

        return fromString(texto, GraphRepresentation.ADJACENCY_LIST);
    }

    public static Graph<String> fromString(String texto,
                                          GraphRepresentation representacion)
            throws InvalidGraphFormatException{

        try(BufferedReader reader = new BufferedReader(new StringReader(texto))){

            return parse(reader, representacion);
        }
        catch(IOException e){
            throw new UncheckedIOException(e);
        }
    }

    //Interpretar el contenido del texto

    private static Graph<String> parse(BufferedReader reader,
                                       GraphRepresentation representacion)
            throws IOException, InvalidGraphFormatException{

        GraphType tipo = null;
        Graph<String> grafo = null;

        boolean ponderado = false;

        String linea;
        int numLinea = 0;

        while((linea = reader.readLine()) != null){

            numLinea++;
            linea = linea.trim();

            //Ignoramos comentarios y lineas vacias

            if(linea.isEmpty() || linea.startsWith("#")){
                continue;
            }

            //Identificamos el tipo de grafo

            if(tipo == null){

                if(linea.equalsIgnoreCase("tipo: dirigido")){
                    tipo = GraphType.DIRECTED;
                }
                else if(linea.equalsIgnoreCase("tipo: no-dirigido")){
                    tipo = GraphType.UNDIRECTED;
                }
                else{
                    throw new InvalidGraphFormatException(
                        numLinea, "Tipo de grafo invalido."
                    );
                }

                continue;
            }

            //Identificamos si el grafo es ponderado

            if(grafo == null){

                if(linea.equalsIgnoreCase("ponderado: si")
                    || linea.equalsIgnoreCase("ponderado: sí")){

                    ponderado = true;
                }
                else if(linea.equalsIgnoreCase("ponderado: no")){
                    ponderado = false;
                }
                else{
                    throw new InvalidGraphFormatException(
                        numLinea, "Ponderacion invalida."
                    );
                }

                grafo = GraphFactory.getInstance().createGraph(
                    tipo, representacion, ponderado
                );

                continue;
            }

            //Leemos los vertices y las aristas

            String[] datos = linea.split("\\s+");

            if(linea.startsWith("tipo:")
                || linea.startsWith("ponderado:")){

                throw new InvalidGraphFormatException(
                    numLinea, "Encabezado repetido."
                );
            }

            //Vertice aislado

            if(datos.length == 1){

                grafo.addVertex(datos[0]);
                continue;
            }

            //Validamos la cantidad de datos

            int cantidadEsperada = ponderado ? 3 : 2;

            if(datos.length != cantidadEsperada){

                throw new InvalidGraphFormatException(
                    numLinea, "Cantidad de datos incorrecta."
                );
            }

            String origen = datos[0];
            String destino = datos[1];

            double peso = 1.0;

            try{

                if(ponderado){
                    peso = Double.parseDouble(datos[2]);
                }

                grafo.addVertex(origen);
                grafo.addVertex(destino);

                grafo.addEdge(origen, destino, peso);
            }
            catch(IllegalArgumentException e){

                throw new InvalidGraphFormatException(
                    numLinea, "Arista invalida: " + e.getMessage()
                );
            }
        }

        //Verificamos que se haya creado el grafo

        if(grafo == null){

            throw new InvalidGraphFormatException(
                numLinea + 1, "Encabezado incompleto."
            );
        }

        return grafo;
    }
}
