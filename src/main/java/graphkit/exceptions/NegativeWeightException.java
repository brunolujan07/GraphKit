package graphkit.exceptions;

/**
    Excepcion de tipo unchecked utilizada cuando se intenta ejecutar
    un algoritmo que no admite pesos negativos, como Dijkstra.
    Esto no impide almacenar dichos pesos dentro del grafo.
 */
public class NegativeWeightException extends RuntimeException {

    public NegativeWeightException(double peso) {
        super("El algoritmo no admite pesos negativos: " + peso);
    }
    
    
}
