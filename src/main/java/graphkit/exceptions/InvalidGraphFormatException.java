package graphkit.exceptions;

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
