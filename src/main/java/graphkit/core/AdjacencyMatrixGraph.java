
package graphkit.core;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Implementacion de un grafo mediante una matriz de adyacencia dinamica.
 * Utilizamos listas para almacenar los pesos de las conexiones y asociamos
 * cada vertice con un indice de la matriz. Los valores null representan
 * la ausencia de una arista, permitiendo almacenar pesos iguales a cero.
 */
public class AdjacencyMatrixGraph<V> extends AbstractGraph<V>{

    private final List<V> indices;
    private final List<List<Double>> matriz;

    public AdjacencyMatrixGraph(boolean dirigido, boolean ponderado){

        super(dirigido, ponderado);

        this.indices = new ArrayList<>();
        this.matriz = new ArrayList<>();
    }

    //Agregar un vertice a la matriz

    @Override
    protected void insertVertex(V vertex){

        indices.add(vertex);

        //Agregamos una columna a cada fila existente
        for(List<Double> fila : matriz){
            fila.add(null);
        }

        //Creamos una nueva fila
        List<Double> nuevaFila = new ArrayList<>();

        for(int i = 0; i < indices.size(); i++){
            nuevaFila.add(null);
        }

        matriz.add(nuevaFila);
    }

    //Eliminar un vertice de la matriz

    @Override
    protected void deleteVertex(V vertex){

        int indice = indices.indexOf(vertex);

        //Eliminamos la fila correspondiente
        matriz.remove(indice);

        //Eliminamos la columna correspondiente
        for(List<Double> fila : matriz){
            fila.remove(indice);
        }

        indices.remove(indice);
    }

    //Agregar, modificar o eliminar una conexion

    @Override
    protected void writeWeight(V origen, V destino, Double peso){

        int fila = indices.indexOf(origen);
        int columna = indices.indexOf(destino);

        matriz.get(fila).set(columna, peso);
    }

    //Consultar el peso de una conexion

    @Override
    protected Double readWeight(V origen, V destino){

        int fila = indices.indexOf(origen);
        int columna = indices.indexOf(destino);

        return matriz.get(fila).get(columna);
    }

    //Obtener los vecinos de un vertice

    @Override
    protected Set<V> adjacentVertices(V vertex){

        Set<V> vecinos = new LinkedHashSet<>();

        int fila = indices.indexOf(vertex);

        for(int i = 0; i < indices.size(); i++){

            if(matriz.get(fila).get(i) != null){
                vecinos.add(indices.get(i));
            }
        }

        return vecinos;
    }

    //Obtener la representacion del grafo

    @Override
    public GraphRepresentation getRepresentation(){
        return GraphRepresentation.ADJACENCY_MATRIX;
    }

    //Crear un grafo vacio para la clonacion

    @Override
    protected Graph<V> newEmptyGraph(){
        return new AdjacencyMatrixGraph<>(
            isDirected(), isWeighted()
        );
    }

}
