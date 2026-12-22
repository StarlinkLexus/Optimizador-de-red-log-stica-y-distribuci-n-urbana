package Pruebas;

import Algoritmos.*;
import Estructura.Grafo;
import IO.LectorCSV;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AlgoritmosTest {

    private Grafo grafo;

    @BeforeEach
    void setUp() throws IOException {
        // Se recarga limpio antes de cada prueba para que los cierres viales no afecten a las demás
        grafo = LectorCSV.cargarRed("data/nodos.csv", "data/aristas.csv");
    }

    // --- PRUEBAS MÓDULO 1 ---

    @Test
    void testBFSRutaMenosParadas() {
        List<String> ruta = BFS.rutaMenosParadas(grafo, "B01", "P01");
        assertEquals(Arrays.asList("B01", "C01", "P01"), ruta);
    }

    @Test
    void testDFSCasoBordeNodoAisladoYCiclos() {
        Set<String> alcanzables = DFS.nodosAlcanzables(grafo, "B01");
        assertFalse(alcanzables.contains("P04"), "P04 es aislado y no debe ser alcanzable");
        assertFalse(DFS.tieneCiclos(grafo), "Con C02->P01 inactiva no debe haber ciclos");
    }

    @Test
    void testMSTCostoTotal() {
        MST.ResultadoMST res = MST.calcularKruskal(grafo);
        assertEquals(43.20, res.costoTotal, 0.01);
        assertEquals(6, res.aristasMST.size());
    }

    // --- PRUEBAS MÓDULO 2 ---

    @Test
    void testDijkstraRutaOptima() {
        Dijkstra.ResultadoDijkstra res = Dijkstra.calcularRutaOptima(grafo, "B01", "P01");
        assertEquals(Arrays.asList("B01", "C01", "P01"), res.ruta);
        assertEquals(12.7, res.costoTotal, 0.01);
    }

    @Test
    void testEdmondsKarpFlujoMaximoYCuelloDeBotella() {
        EdmondsKarp.ResultadoFlujo res = EdmondsKarp.calcularFlujoMaximo(grafo, "B01", "P01");
        assertEquals(250, res.flujoMaximo);
        assertTrue(res.aristasSaturadas.stream()
                .anyMatch(a -> a.getOrigen().equals("C01") && a.getDestino().equals("P01")));
    }

    @Test
    void testContingenciaCierreVial() {
        // 1. Cerramos C01 -> P01 (y C02 -> P01 ya está inactiva en CSV)
        grafo.cambiarEstadoArista("C01", "P01", false);
        Dijkstra.ResultadoDijkstra sinRuta = Dijkstra.calcularRutaOptima(grafo, "B01", "P01");
        assertTrue(sinRuta.ruta.isEmpty(), "No debe existir ruta activa");
        assertEquals(0, EdmondsKarp.calcularFlujoMaximo(grafo, "B01", "P01").flujoMaximo);

        // 2. Reabrimos C02 -> P01: debe encontrar la ruta alternativa B01 -> C02 -> P01
        grafo.cambiarEstadoArista("C02", "P01", true);
        Dijkstra.ResultadoDijkstra alternativa = Dijkstra.calcularRutaOptima(grafo, "B01", "P01");
        assertEquals(Arrays.asList("B01", "C02", "P01"), alternativa.ruta);
        assertEquals(19.5, alternativa.costoTotal, 0.01);
    }

    @Test
    void testCasoBordeNodoAisladoEnDijkstraYBFS() {
        assertTrue(BFS.rutaMenosParadas(grafo, "B01", "P04").isEmpty());
        assertTrue(Dijkstra.calcularRutaOptima(grafo, "B01", "P04").ruta.isEmpty());
        assertEquals(0, EdmondsKarp.calcularFlujoMaximo(grafo, "B01", "P04").flujoMaximo);
    }
}