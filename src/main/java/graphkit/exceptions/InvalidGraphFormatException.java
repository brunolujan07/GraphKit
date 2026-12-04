package graphkit.exceptions;

/**
    Excepcion de tipo checked que utilizamos durante la lectura
    de grafos desde archivos o cadenas de texto. Almacena el numero
    de linea en el que se encontro el error para facilitar su identificacion.
 */
public class InvalidGraphFormatException extends Exception {

    private final int lineNumber;

    public InvalidGraphFormatException(int lineNumber, String mensaje) {
        super("Error en la linea " + lineNumber + ": " + mensaje);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
    
}
