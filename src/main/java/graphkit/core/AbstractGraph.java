package graphkit.core;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.Objects;

import graphkit.exceptions.VertexNotFoundException;
import graphkit.exceptions.EdgeNotFoundException;

/**
 * Clase abstracta en la que implementamos las operaciones y validaciones
 * que comparten las distintas representaciones de un grafo. De esta manera
 * evitamos repetir codigo en las clases de lista y matriz de adyacencia,
 * dejando que cada una se encargue de su propio almacenamiento.
 */

public abstract class AbstractGraph<V> implements Graph<V>{

    private final boolean dirigido;
    private final boolean ponderado;
    private final Set<V> vertices;
    private int numAristas;

    /*
        Inicializamos las caracteristicas del grafo, su conjunto de vertices
        y el contador de aristas, el cual comienza en cero
    */

    public AbstractGraph(boolean dirigido, boolean ponderado) {
        this.dirigido = dirigido;
        this.ponderado = ponderado;
        this.vertices = new LinkedHashSet<>();
        this.numAristas = 0;
    }

    //Implementación de la clase Graph

    /*
        Indica si el grafo es dirigido, es decir, si las aristas
        tienen un sentido especifico entre sus vertices
    */
    @Override
    public boolean isDirected() {
        return dirigido;
    }


    /*
        Indica si el grafo es ponderado y, por lo tanto,
        permite asignar distintos pesos a sus aristas
    */
    @Override
    public boolean isWeighted() {
        return ponderado;
    }


    /*
        Obtenemos el tipo de grafo mediante la enumeracion GraphType,
        dependiendo de si este es dirigido o no dirigido
    */
    @Override
    public GraphType getType() {
        if (dirigido) {
            return GraphType.DIRECTED;
        }
        return GraphType.UNDIRECTED;
    }


    //Número de vertices
    @Override
    public int vertexCount() {
        return vertices.size();
    }

    //Número de aristas
    @Override
    public int edgeCount() {
        return numAristas;
    }

    //Operaciones internas para AdjacencyListGraph y MatrixGraph

    //Operación interna para insertar un vertice
    protected abstract void insertVertex(V vertex);

    //Operación interna para eliminar un vertice
    protected abstract void deleteVertex(V vertex);

    //Permite definir o modificar el peso de una conexion, si el peso es null se elimina la conexion 
    protected abstract void writeWeight(V origen, V destino, Double peso);

    //Recupera el peso almacenado entre dos vertices, devuelve null si no hay conexión 
    protected abstract Double readWeight(V origen, V destino);

    //Obtiene los vertices adyacentes a un vertice
    protected abstract Set<V> adjacentVertices(V vertex);

    //Crea un grafo vacio con las mismas caracteristicas y representacion que el origianl para usarlo en la clonacion
    protected abstract Graph<V> newEmptyGraph();

    //Validacion de vertices

    //Verificamos que un vertice exista, de otra manera lanzamos una excepcion de VertexNotFound
    protected void validateVertex(V vertex) {
        if (!containsVertex(vertex)) {
            throw new VertexNotFoundException(vertex);
        }
    }

    //Operaciones con vertices

    //Agregamos el vertice al grafo siempre y cuando esye no exista de antemano, y actualizamos tanto el conjunt
    //como el almacenamiento
    @Override
    public boolean addVertex(V vertex) {

        Objects.requireNonNull(vertex);

        if (containsVertex(vertex)) {
            return false;
        }

        insertVertex(vertex);
        vertices.add(vertex);

        return true;
    }

    //Eliminamos el vertice junto con sus conexiones y actualizamos el contador de aristas del grafo 
    @Override
    public boolean removeVertex(V vertex) {

        if (!containsVertex(vertex)) {
            return false;
        }

        numAristas -= degree(vertex);

        deleteVertex(vertex);
        vertices.remove(vertex);

        return true;
    }

    //Verifica si un vertice pertenece al grafo mediante una búsqueda en el conjunto de vertices
    @Override
    public boolean containsVertex(V vertex) {
        return vertices.contains(vertex);
    }

    //Devuelve una copia no modificable del conjunto de vertices,
    //evitando que se altere directamente la estructura interna
    @Override
    public Set<V> vertices() {
        return Collections.unmodifiableSet(
            new LinkedHashSet<>(vertices)
        ); //devolvemos una copia inmodificable 
    }

    //Operaciones con aristas

    //Agregamos una arista utilizando un peso predeterminado de uno,
    //reutilizando el metodo que recibe el peso como parametro.
    @Override
    public void addEdge(V origen, V destino) {
        addEdge(origen, destino, 1.0);
    }

    //Validamos los vertices y el peso antes de agregar o actualizar
    //una arista, almacenando tambien su inversa si el grafo no es dirigido.
    @Override
    public void addEdge(V origen, V destino, double peso) {

        validateVertex(origen);
        validateVertex(destino);

        if (origen.equals(destino)) {
            throw new IllegalArgumentException(
                "No se permiten lazos."
            );
        }

        if (!Double.isFinite(peso)) {
            throw new IllegalArgumentException("Peso invalido.");
        }

        if (!ponderado && peso != 1.0) {
            throw new IllegalArgumentException(
                "El grafo no es ponderado."
            );
        }

        if (!containsEdge(origen, destino)) {
            numAristas++;
        }

        writeWeight(origen, destino, peso);

        if (!dirigido) {
            writeWeight(destino, origen, peso);
        }
    }


    @Override
    public boolean removeEdge(V origen, V destino) {

        if (!containsEdge(origen, destino)) {
            return false;
        }

        writeWeight(origen, destino, null);

        if (!dirigido) {
            writeWeight(destino, origen, null);
        }

        numAristas--;

        return true;
    }

    @Override
    public boolean containsEdge(V origen, V destino) {

        if (!containsVertex(origen) || !containsVertex(destino)) {
            return false;
        }

        return readWeight(origen, destino) != null;
    }

    //Consultar y modificar pesos

    @Override
    public double getWeight(V origen, V destino) {

        validateVertex(origen);
        validateVertex(destino);

        Double peso = readWeight(origen, destino);

        if (peso == null) {
            throw new EdgeNotFoundException(origen, destino);
        }

        return peso;
    }

    @Override
    public void setWeight(V origen, V destino, double peso) {

        validateVertex(origen);
        validateVertex(destino);

        if (!containsEdge(origen, destino)) {
            throw new EdgeNotFoundException(origen, destino);
        }

        addEdge(origen, destino, peso);
    }

    //Vecinos y grados

    //Devuelve un conjunto no modificable con los vecinos salientes del vertice recibido como parametro 
    @Override
    public Set<V> neighbors(V vertex) {

        validateVertex(vertex);

        return Collections.unmodifiableSet(
            new LinkedHashSet<>(adjacentVertices(vertex))
        );
    }

    //Calcula el grado de salida de unvertice mediante la cantidad de vecinos con los que esta conectado
    @Override
    public int outDegree(V vertex) {

        validateVertex(vertex);

        return adjacentVertices(vertex).size();
    }

    //Calcula el grado de entrada de un vertice contando las aristas que llegan 
    @Override
    public int inDegree(V vertex) {

        validateVertex(vertex);

        if (!dirigido) {
            return outDegree(vertex);
        }

        int grado = 0;

        for (V v : vertices) {
            if (containsEdge(v, vertex)) {
                grado++;
            }
        }

        return grado;
    }

    //Calcula el grado total de un vertice, en los dirigidos es la suma de sus grados de entrada y salida 
    @Override
    public int degree(V vertex) {

        if (!dirigido) {
            return outDegree(vertex);
        }

        return inDegree(vertex) + outDegree(vertex);
    }
    
    //Obtener las aristas del grafo

    //Recorremos las adyacencias para construir un conjunto de aristas
    private Set<Edge<V>> collectEdges(boolean incluirInversas) {

        Set<Edge<V>> aristas = new LinkedHashSet<>();
        Set<V> visitados = new LinkedHashSet<>();

        for (V origen : vertices) {

            for (V destino : adjacentVertices(origen)) {

                if (!dirigido && !incluirInversas
                        && visitados.contains(destino)) {
                    continue;
                }

                aristas.add(new Edge<>(
                    origen,
                    destino,
                    readWeight(origen, destino)
                ));
            }

            visitados.add(origen);
        }

        return aristas;
    }

    //Devuelve un conjunto No modificable de las aristas del grafo, evitando conexiones duplicadas en grafos no dirigidos
    @Override
    public Set<Edge<V>> edges() {
        return Collections.unmodifiableSet(
            collectEdges(false)
        );
    }

    //Construimos una copia del grafo con su almacenamiento independiente, conservando las propiedades del grafo original
    @Override
    public Graph<V> clone() {

        Graph<V> copia = newEmptyGraph();

        for (V vertex : vertices) {
            copia.addVertex(vertex);
        }

        for (Edge<V> arista : edges()) {

            copia.addEdge(
                arista.getSource(),
                arista.getDestination(),
                arista.getWeight()
            );
        }

        return copia;
    }

    @Override
    public String toString() {

        StringBuilder resultado = new StringBuilder();

        for (V origen : vertices) {

            resultado.append(origen).append(": ");

            for (V destino : adjacentVertices(origen)) {

                resultado.append(destino);

                if (ponderado) {
                    resultado.append("(")
                             .append(getWeight(origen, destino))
                             .append(")");
                }

                resultado.append(" ");
            }

            resultado.append("\n");
        }

        return resultado.toString();
    }

    //Comparamos 2 grafos a partir de sus caracteristicas vertices y aristas
    @Override
    public boolean equals(Object obj){

        if(this == obj){
            return true;
        }

        if(!(obj instanceof AbstractGraph<?>)){
            return false;
        }

        AbstractGraph<?> other = (AbstractGraph<?>) obj;

        return dirigido == other.dirigido
            && ponderado == other.ponderado
            && vertices.equals(other.vertices)
            && collectEdges(true).equals(other.collectEdges(true));
    }

    //Generamos un codigo hash utilizando los mismos elementos que tomamos en cuenta para equals 
    @Override
    public int hashCode(){

        return Objects.hash(
            dirigido,
            ponderado,
            vertices,
            collectEdges(true)
        );
    }
}

