package graphkit.exceptions;

public class VertexNotFoundException extends RuntimeException{

    public VertexNotFoundException(Object vertex) {
        super("El vertice " + vertex + " no existe en el grafo.");
    }
    
}
