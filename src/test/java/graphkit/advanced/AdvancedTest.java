package graphkit.advanced;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphkit.core.AdjacencyListGraph;
import graphkit.core.AdjacencyMatrixGraph;
import graphkit.core.Graph;
import graphkit.exceptions.InvalidGraphFormatException;

public class AdvancedTest {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {
        probarCliques(new AdjacencyListGraph<>(false, false));
        probarCliques(new AdjacencyMatrixGraph<>(false, false));
        probarColoracion();
        probarIsomorfismo();
        probarSubgrafo();
        probarEuleriano();
        probarHavelHakimi();

        System.out.println("\nAprobadas: " + aprobadas + " | Fallidas: " + fallidas);
    }

    private static void check(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("OK     " + nombre);
        } else {
            fallidas++;
            System.out.println("FALLO  " + nombre);
        }
    }

    private static Graph<String> crear(Graph<String> g, String... aristas) {
        for (String arista : aristas) {
            String[] partes = arista.split("-");
            g.addVertex(partes[0]);
            g.addVertex(partes[1]);
            g.addEdge(partes[0], partes[1]);
        }
        return g;
    }

    private static void probarCliques(Graph<String> g) {
        crear(g, "A-B", "A-C", "B-C", "B-D", "C-D", "D-E");
        Cliques<String> cliques = new Cliques<>(g);

        check("cliques maximales (" + g.getRepresentation() + ")", cliques.maximalCliques().size() == 3);
        check("clique maximo de tamano 3", cliques.cliqueNumber() == 3);
        check("clique maximal minimo es D-E", cliques.minimumMaximalClique().equals(Set.of("D", "E")));
    }

    private static void probarColoracion() {
        Graph<String> ciclo5 = crear(new AdjacencyListGraph<>(false, false),
                "1-2", "2-3", "3-4", "4-5", "5-1");
        Map<String, Integer> exacta = new GraphColoring<>(ciclo5).exactColoring();

        check("ciclo de 5 necesita 3 colores", GraphColoring.countColors(exacta) == 3);
        check("coloracion valida", esValida(ciclo5, exacta));

        Graph<String> bipartito = crear(new AdjacencyMatrixGraph<>(false, false),
                "a-x", "a-y", "b-x", "b-y", "c-y");
        check("bipartito tiene numero cromatico 2", new GraphColoring<>(bipartito).chromaticNumber() == 2);
        check("voraz es valida", esValida(bipartito, new GraphColoring<>(bipartito).greedyColoring()));
    }

    private static boolean esValida(Graph<String> g, Map<String, Integer> r) {
        for (String v : g.vertices()) {
            for (String u : g.neighbors(v)) {
                if (r.get(u).equals(r.get(v))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void probarIsomorfismo() {
        Graph<String> g1 = crear(new AdjacencyListGraph<>(false, false), "A-B", "B-C", "C-D", "D-A");
        Graph<String> g2 = crear(new AdjacencyMatrixGraph<>(false, false), "w-y", "y-x", "x-z", "z-w");
        Graph<String> camino = crear(new AdjacencyListGraph<>(false, false), "1-2", "2-3", "3-4", "1-3");

        Map<String, String> m = new Isomorphism<>(g1).findIsomorphism(g2);
        check("ciclos de 4 son isomorfos", m != null);
        check("el mapeo conserva aristas", m != null && g2.containsEdge(m.get("A"), m.get("B")));
        check("ciclo y otro grafo no son isomorfos", !new Isomorphism<>(g1).isIsomorphic(camino));
    }

    private static void probarSubgrafo() {
        Graph<String> k4 = crear(new AdjacencyListGraph<>(false, false),
                "A-B", "A-C", "A-D", "B-C", "B-D", "C-D");
        Graph<String> camino3 = crear(new AdjacencyListGraph<>(false, false), "1-2", "2-3");
        SubgraphMatcher<String> matcher = new SubgraphMatcher<>(k4);

        check("camino de 3 es subgrafo de K4", matcher.isSubgraph(camino3));
        check("camino de 3 no es subgrafo inducido de K4", !matcher.isInducedSubgraph(camino3));
    }

    private static void probarEuleriano() {
        Graph<String> casita = crear(new AdjacencyListGraph<>(false, false),
                "A-B", "B-C", "C-D", "D-A", "A-E", "B-E");
        EulerianPath<String> e = new EulerianPath<>(casita);
        List<String> ruta = e.findPath();

        check("la casita tiene camino euleriano", e.hasEulerianPath() && !e.hasEulerianCircuit());
        check("el camino usa todas las aristas", ruta.size() == casita.edgeCount() + 1);

        Graph<String> dirigido = crear(new AdjacencyMatrixGraph<>(true, false), "A-B", "B-C", "C-A");
        check("ciclo dirigido tiene circuito", new EulerianPath<>(dirigido).hasEulerianCircuit());

        Graph<String> estrella = crear(new AdjacencyListGraph<>(false, false), "c-1", "c-2", "c-3");
        check("estrella de 3 no es euleriana", !new EulerianPath<>(estrella).hasEulerianPath());
    }

    private static void probarHavelHakimi() throws IOException, InvalidGraphFormatException {
        check("[3,3,2,2,2] es graficable", HavelHakimi.isGraphical(Arrays.asList(3, 3, 2, 2, 2)));
        check("[3,3,1,1] no es graficable", !HavelHakimi.isGraphical(Arrays.asList(3, 3, 1, 1)));

        Graph<Integer> g = HavelHakimi.buildGraph(Arrays.asList(3, 3, 2, 2, 2));
        check("grafo construido respeta grados", g.degree(1) == 3 && g.degree(2) == 3 && g.edgeCount() == 6);

        try {
            HavelHakimi.buildGraph(Arrays.asList(4, 1));
            check("lanza excepcion si no es graficable", false);
        } catch (IllegalArgumentException ex) {
            check("lanza excepcion si no es graficable", true);
        }

        File archivo = File.createTempFile("grados", ".txt");
        archivo.deleteOnExit();
        try (FileWriter escritor = new FileWriter(archivo)) {
            escritor.write("# secuencia de prueba\n[3, 3, 2, 2, 2]\n");
        }
        check("lee secuencia desde archivo", HavelHakimi.fromFile(archivo.getPath()).edgeCount() == 6);
    }
}
