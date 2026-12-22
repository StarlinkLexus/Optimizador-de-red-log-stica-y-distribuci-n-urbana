package Pruebas;

import Algoritmos.*;
import Estructura.Grafo;
import IO.LectorCSV;
import java.util.List;
import java.util.Set;
import Modelo.Arista;

public class PruebaModulo1 {
    public static void main(String[] args) {
        try {
            // 1. Cargar datos externos
            Grafo grafo = LectorCSV.cargarRed("data/nodos.csv", "data/aristas.csv");
            System.out.println("=== RED CARGADA ===");
            System.out.println("Total de nodos: " + grafo.getListaIds().size());
            System.out.println("Nodos: " + grafo.getListaIds());
            System.out.println("Matriz inicializada: " + (grafo.getMatrizAdyacencia() != null ? "SÍ (" + grafo.getMatrizAdyacencia().length + "x" + grafo.getMatrizAdyacencia().length + ")" : "NO"));

            String origen = "B01";
            String destino = "P01";

            // 2. Probar BFS (Ruta con menos paradas)
            System.out.println("\n--- PRUEBA BFS (" + origen + " -> " + destino + ") ---");
            List<String> rutaBFS = BFS.rutaMenosParadas(grafo, origen, destino);
            System.out.println("Ruta con menos paradas: " + (rutaBFS.isEmpty() ? "SIN RUTA" : rutaBFS));
            System.out.println("Total de saltos: " + (rutaBFS.isEmpty() ? 0 : rutaBFS.size() - 1));

            // 3. Probar DFS (Conectividad, nodos aislados y ciclos)
            System.out.println("\n--- PRUEBA DFS (desde " + origen + ") ---");
            Set<String> alcanzables = DFS.nodosAlcanzables(grafo, origen);
            List<String> aislados = DFS.encontrarNodosNoAlcanzables(grafo, origen);
            boolean tieneCiclos = DFS.tieneCiclos(grafo);
            System.out.println("Alcanzables (" + alcanzables.size() + "): " + alcanzables);
            System.out.println("No alcanzables / Aislados (" + aislados.size() + "): " + aislados);
            System.out.println("¿La red tiene ciclos?: " + (tieneCiclos ? "SÍ" : "NO"));

            // 4. Probar MST (Kruskal - Red Troncal)
            System.out.println("\n--- PRUEBA MST (KRUSKAL) ---");
            MST.ResultadoMST resMST = MST.calcularKruskal(grafo);
            System.out.printf("Costo total del MST: %.2f\n", resMST.costoTotal);
            System.out.println("Aristas seleccionadas:");
            for (Arista a : resMST.aristasMST) {
                System.out.println("  " + a.getOrigen() + " -- " + a.getDestino() + " (Costo: " + a.getCostoDistancia() + ")");
            }

            // 5. Caso borde: Ruta hacia nodo aislado (P04)
            System.out.println("\n--- CASO BORDE: NODO AISLADO (" + origen + " -> P04) ---");
            List<String> rutaAislado = BFS.rutaMenosParadas(grafo, origen, "P04");
            System.out.println("Ruta BFS a P04: " + (rutaAislado.isEmpty() ? "Correcto: no existe ruta válida" : rutaAislado));

        } catch (Exception e) {
            System.out.println("Error al probar el Módulo 1: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
