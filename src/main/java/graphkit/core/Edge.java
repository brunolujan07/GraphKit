package graphkit.core;

import java.util.Objects;

public final class Edge<V> {

    private final V source;
    private final V destination;
    private final double weight;


    // Constructor para aristas ponderadas
    public Edge(V source, V destination, double weight) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }

    // Constructor para aristas no ponderadas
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

    @Override
    public int hashCode() {
        return Objects.hash(source, destination, weight);
    }
    
}
