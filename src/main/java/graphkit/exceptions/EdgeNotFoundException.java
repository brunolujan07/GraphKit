package graphkit.exceptions;

public class EdgeNotFoundException extends RuntimeException{

    public EdgeNotFoundException(Object origen, Object destino) {
        super("No existe una arista entre " + origen + " y " + destino);
    }
    
}