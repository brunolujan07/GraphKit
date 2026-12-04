
package graphkit.core;

import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;


/**
 * Implementacion de un grafo mediante listas de adyacencia utilizando
 * mapas anidados, en los que cada vertice tiene asociado un conjunto
 * de conexiones y sus respectivos pesos. Heredamos de AbstractGraph
 * para reutilizar las operaciones y validaciones generales del grafo.
 */
public class AdjacencyListGraph<V> extends AbstractGraph<V>{

    private final Map<V, Map<V, Double>> adyacencias;

    public AdjacencyListGraph(boolean dirigido, boolean ponderado){
        super(dirigido, ponderado);
        this.adyacencias = new LinkedHashMap<>();
    }

    //Agregar un vertice al mapa principal

    @Override
    protected void insertVertex(V vertex){
        adyacencias.put(vertex, new LinkedHashMap<>());
    }

    //Eliminar un vertice y sus conexiones

    @Override
    protected void deleteVertex(V vertex){

        adyacencias.remove(vertex);

        for(Map<V, Double> vecinos : adyacencias.values()){
            vecinos.remove(vertex);
        }
    }

    //Agregar, modificar o eliminar una conexion

    @Override
    protected void writeWeight(V origen, V destino, Double peso){

        if(peso == null){
            adyacencias.get(origen).remove(destino);
        }
        else{
            adyacencias.get(origen).put(destino, peso);
        }
    }

    //Consultar el peso de una conexion

    @Override
    protected Double readWeight(V origen, V destino){
        return adyacencias.get(origen).get(destino);
    }

    //Obtener los vecinos de un vertice

    @Override
    protected Set<V> adjacentVertices(V vertex){
        return adyacencias.get(vertex).keySet();
    }

    //Obtener la representacion del grafo

    @Override
    public GraphRepresentation getRepresentation(){
        return GraphRepresentation.ADJACENCY_LIST;
    }

    //Crear un grafo vacio para la clonacion

    @Override
    protected Graph<V> newEmptyGraph(){
        return new AdjacencyListGraph<>(
            isDirected(), isWeighted()
        );
    }

}
