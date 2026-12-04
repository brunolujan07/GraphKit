package graphkit.exceptions;

public class NegativeWeightException extends RuntimeException {

    public NegativeWeightException(double peso) {
        super("El algoritmo no admite pesos negativos: " + peso);
    }
    
    
}
