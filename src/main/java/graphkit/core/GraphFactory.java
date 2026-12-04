package graphkit.core;


/**
 * Clase encargada de crear grafos de acuerdo con las caracteristicas
 * solicitadas por el usuario. Implementamos el patron Singleton para
 * contar con una unica instancia de la fabrica, desde la cual podemos
 * construir grafos de distintos tipos y representaciones.
 */
public final class GraphFactory{

    private static final GraphFactory instance = new GraphFactory();

    //Constructor privado para evitar otras instancias

    private GraphFactory(){
    }

    //Obtener la unica instancia de la clase

    public static GraphFactory getInstance(){
        return instance;
    }

    //Crear un grafo segun sus caracteristicas

    public <V> Graph<V> createGraph(GraphType tipo,
                                   GraphRepresentation representacion,
                                   boolean ponderado){

        if(tipo == null || representacion == null){
            throw new IllegalArgumentException(
                "Las caracteristicas del grafo no pueden ser nulas."
            );
        }

        boolean dirigido = tipo == GraphType.DIRECTED;

        switch(representacion){

            case ADJACENCY_LIST:
                return new AdjacencyListGraph<>(dirigido, ponderado);

            case ADJACENCY_MATRIX:
                return new AdjacencyMatrixGraph<>(dirigido, ponderado);

            default:
                throw new IllegalArgumentException(
                    "Representacion invalida."
                );
        }
    }
}

