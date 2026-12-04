package graphkit.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado de una busqueda de camino: vertices en orden y costo total.
 * Si no hay camino, la lista esta vacia y el costo es infinito.
 */
public final class Path<V> {

    private final List<V> vertices;
    private final double costo;

    Path(List<V> vertices, double costo) {
        this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
        this.costo = costo;
    }

    /** @return vertices del origen al destino, o lista vacia si no hay camino */
    public List<V> getVertices() {
        return vertices;
    }

    /** @return suma de los pesos, o infinito si no hay camino */
    public double getCost() {
        return costo;
    }

    /** @return true si se encontro un camino */
    public boolean exists() {
        return !vertices.isEmpty();
    }

    @Override
    public String toString() {
        return exists() ? vertices + " (" + costo + ")" : "Sin camino";
    }
}
