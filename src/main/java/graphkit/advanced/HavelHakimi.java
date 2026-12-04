package graphkit.advanced;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import graphkit.core.Graph;
import graphkit.core.GraphFactory;
import graphkit.core.GraphRepresentation;
import graphkit.core.GraphType;
import graphkit.exceptions.InvalidGraphFormatException;

public final class HavelHakimi {

    private HavelHakimi() {
    }

    /** Verifica si existe un grafo simple con esa secuencia de grados. */
    public static boolean isGraphical(List<Integer> secuencia) {
        if (secuencia == null) {
            throw new IllegalArgumentException("La secuencia no puede ser nula.");
        }

        List<Integer> grados = new ArrayList<>(secuencia);
        int suma = 0;

        for (int g : grados) {
            if (g < 0) {
                return false;
            }
            suma += g;
        }

        if (suma % 2 != 0) {
            return false;
        }

        while (true) {
            Collections.sort(grados, Collections.reverseOrder());

            if (grados.isEmpty() || grados.get(0) == 0) {
                return true;
            }

            int d = grados.remove(0);

            if (d > grados.size()) {
                return false;
            }

            for (int i = 0; i < d; i++) {
                grados.set(i, grados.get(i) - 1);
                if (grados.get(i) < 0) {
                    return false;
                }
            }
        }
    }

    /** Construye un grafo con vertices 1..n que cumple la secuencia. */
    public static Graph<Integer> buildGraph(List<Integer> secuencia) {
        if (!isGraphical(secuencia)) {
            throw new IllegalArgumentException("La secuencia " + secuencia + " no es graficable.");
        }

        Graph<Integer> grafo = GraphFactory.getInstance().createGraph(
                GraphType.UNDIRECTED, GraphRepresentation.ADJACENCY_LIST, false);

        Map<Integer, Integer> restantes = new HashMap<>();
        List<Integer> vertices = new ArrayList<>();

        for (int i = 0; i < secuencia.size(); i++) {
            grafo.addVertex(i + 1);
            vertices.add(i + 1);
            restantes.put(i + 1, secuencia.get(i));
        }

        while (!vertices.isEmpty()) {
            vertices.sort((a, b) -> restantes.get(b) - restantes.get(a));

            int actual = vertices.remove(0);
            int d = restantes.get(actual);

            for (int i = 0; i < d; i++) {
                int vecino = vertices.get(i);
                grafo.addEdge(actual, vecino);
                restantes.put(vecino, restantes.get(vecino) - 1);
            }
        }

        return grafo;
    }

    /** Lee una secuencia de grados de un archivo, ej. "3, 3, 2, 2, 2" o "[3 3 2 2 2]". */
    public static List<Integer> readSequence(String ruta)
            throws IOException, InvalidGraphFormatException {
        List<Integer> secuencia = new ArrayList<>();

        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            String linea;
            int numero = 0;

            while ((linea = lector.readLine()) != null) {
                numero++;
                linea = linea.replace("[", " ").replace("]", " ").trim();

                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                for (String parte : linea.split("[,\\s]+")) {
                    try {
                        secuencia.add(Integer.parseInt(parte));
                    } catch (NumberFormatException e) {
                        throw new InvalidGraphFormatException(numero, "valor no numerico '" + parte + "'");
                    }
                }
            }
        }

        return secuencia;
    }

    public static Graph<Integer> fromFile(String ruta)
            throws IOException, InvalidGraphFormatException {
        return buildGraph(readSequence(ruta));
    }
}
