package graphkit.core;
import java.util.Set;

/**
 * Clase encargada de crear grafos de acuerdo con las caracteristicas
 * solicitadas por el usuario. Implementamos el patron Singleton para
 * contar con una unica instancia de la fabrica, desde la cual podemos
 * construir grafos de distintos tipos y representaciones.
 */
public interface Graph<V>{

    //Operaciones con vertices

    boolean addVertex(V vertex);
    boolean removeVertex(V vertex);
    boolean containsVertex(V vertex);
    Set<V> vertices();
    int vertexCount();

    //Operaciones con aristas

    void addEdge(V origen, V destino);
    void addEdge(V origen, V destino, double peso);
    boolean removeEdge(V origen, V destino);
    boolean containsEdge(V origen, V destino);
    Set<Edge<V>> edges();
    int edgeCount();

    //Consultar y modificar pesos

    double getWeight(V origen, V destino);
    void setWeight(V origen, V destino, double peso);

    //Vecinos y grados

    Set<V> neighbors(V vertex);
    int degree(V vertex);
    int inDegree(V vertex);
    int outDegree(V vertex);

    //Características del grafo

    boolean isDirected();
    boolean isWeighted();
    GraphType getType();
    GraphRepresentation getRepresentation();

    //Metodos de estandar de la interfaz

    Graph<V> clone();
    String toString();
    boolean equals(Object obj);
    int hashCode();

}