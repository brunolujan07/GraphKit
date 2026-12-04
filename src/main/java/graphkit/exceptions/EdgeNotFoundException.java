package graphkit.exceptions;

/**
    Excepcion de tipo unchecked que utilizamos cuando se intenta
    consultar o modificar una arista inexistente dentro del grafo.
    Su mensaje indica los vertices entre los cuales no existe la conexion.
 */
public class EdgeNotFoundException extends RuntimeException{

    public EdgeNotFoundException(Object origen, Object destino) {
        super("No existe una arista entre " + origen + " y " + destino);
    }
    
}