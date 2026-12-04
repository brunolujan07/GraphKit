package graphkit.exceptions;

/**
    Excepcion de tipo unchecked que lanzamos cuando una operacion
    requiere de un vertice que no se encuentra dentro del grafo.
    El mensaje de la excepcion permite identificar el vertice inexistente.
 */
public class VertexNotFoundException extends RuntimeException{

    public VertexNotFoundException(Object vertex) {
        super("El vertice " + vertex + " no existe en el grafo.");
    }
    
}
