package graphkit.core;

import java.util.Objects;

/**
    Clase generica que representa una arista dentro de un grafo,
    almacenando su vertice de origen, destino y peso. Sus atributos
    son finales para evitar modificaciones que puedan afectar
    su comportamiento dentro de las colecciones del grafo.
 */
public final class Edge<V> {

    private final V source;
    private final V destination;
    private final double weight;


    // Constructor para aristas ponderadas

    //Inicializamos una arista por vertices de origen y destino, y asignandole el peso recibido como parametro 
    public Edge(V source, V destination, double weight) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }

    // Constructor para aristas no ponderadas

    //Construimos una arista conun peso predt de 1 reutilizando el constructor principal de la clase
    public Edge(V source, V destination) {
        this(source, destination, 1.0);
    }

    public V getSource() {
        return source;
    }

    public V getDestination() {
        return destination;
    }

    public double getWeight() {
        return weight;
    }

    @Override 
    public String toString(){
        return source + " -> " + destination + " (" + weight + ")";
    }

    //Determinamos si 2 aristas son iguales comparando sus vertices de origen, destino y sus respectivos pesos
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Edge<?>)) {
            return false;
        }

        Edge<?> other = (Edge<?>) obj;

        return Objects.equals(source, other.source)
                && Objects.equals(destination, other.destination)
                && Double.compare(weight, other.weight) == 0;
    }

    //Generamos un código hash a partir de los atributos de la arista, para que sea consistente con equals y el uso de conjuntos
    @Override
    public int hashCode() {
        return Objects.hash(source, destination, weight);
    }
    
}
