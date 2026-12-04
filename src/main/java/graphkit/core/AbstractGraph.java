package graphkit.core;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.Objects;

import graphkit.exceptions.VertexNotFoundException;
import graphkit.exceptions.EdgeNotFoundException;

public abstract class AbstractGraph<V> implements Graph<V>{

    private final boolean dirigido;
    private final boolean ponderado;
    private final Set<V> vertices;
    private int numAristas;

    public AbstractGraph(boolean dirigido, boolean ponderado) {
        this.dirigido = dirigido;
        this.ponderado = ponderado;
        this.vertices = new LinkedHashSet<>();
        this.numAristas = 0;
    }

    //Implementación de la clase Graph

    @Override
    public boolean isDirected() {
        return dirigido;
    }

    @Override
    public boolean isWeighted() {
        return ponderado;
    }

    @Override
    public GraphType getType() {
        if (dirigido) {
            return GraphType.DIRECTED;
        }
        return GraphType.UNDIRECTED;
    }

    @Override
    public int vertexCount() {
        return vertices.size();
    }

    @Override
    public int edgeCount() {
        return numAristas;
    }

    //Operaciones internas para AdjacencyListGraph y MatrixGraph

    protected abstract void insertVertex(V vertex);

    protected abstract void deleteVertex(V vertex);

    protected abstract void writeWeight(V origen, V destino, Double peso);

    protected abstract Double readWeight(V origen, V destino);

    protected abstract Set<V> adjacentVertices(V vertex);

    protected abstract Graph<V> newEmptyGraph();

    //Validacion de vertices

    protected void validateVertex(V vertex) {
        if (!containsVertex(vertex)) {
            throw new VertexNotFoundException(vertex);
        }
    }

    //Operaciones con vertices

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

    @Override
    public boolean containsVertex(V vertex) {
        return vertices.contains(vertex);
    }

    @Override
    public Set<V> vertices() {
        return Collections.unmodifiableSet(
            new LinkedHashSet<>(vertices)
        ); //devolvemos una copia inmodificable 
    }

     //Operaciones con aristas

    @Override
    public void addEdge(V origen, V destino) {
        addEdge(origen, destino, 1.0);
    }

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

    @Override
    public Set<V> neighbors(V vertex) {

        validateVertex(vertex);

        return Collections.unmodifiableSet(
            new LinkedHashSet<>(adjacentVertices(vertex))
        );
    }

    @Override
    public int outDegree(V vertex) {

        validateVertex(vertex);

        return adjacentVertices(vertex).size();
    }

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

    @Override
    public int degree(V vertex) {

        if (!dirigido) {
            return outDegree(vertex);
        }

        return inDegree(vertex) + outDegree(vertex);
    }
        //Obtener las aristas del grafo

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

    @Override
    public Set<Edge<V>> edges() {
        return Collections.unmodifiableSet(
            collectEdges(false)
        );
    }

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

