package Algoritmos;

import Estructura.Grafo;
import java.util.*;
import Modelo.Arista;

public class EdmondsKarp {

    public static class ResultadoFlujo {
        public final int flujoMaximo;
        public final List<Arista> aristasSaturadas;

        public ResultadoFlujo(int flujoMaximo, List<Arista> aristasSaturadas) {
            this.flujoMaximo = flujoMaximo;
            this.aristasSaturadas = aristasSaturadas;
        }
    }

    public static ResultadoFlujo calcularFlujoMaximo(Grafo grafo, String origen, String destino) {
        if (!grafo.getNodos().containsKey(origen) || !grafo.getNodos().containsKey(destino)
                || origen.equals(destino)) {
            return new ResultadoFlujo(0, new ArrayList<>());
        }

        List<String> ids = grafo.getListaIds();
        int n = ids.size();
        int s = grafo.getIndiceNodo(origen);
        int t = grafo.getIndiceNodo(destino);

        // Matriz de capacidades residuales (solo aristas activas)
        int[][] residual = new int[n][n];
        for (String uId : ids) {
            int u = grafo.getIndiceNodo(uId);
            for (Arista a : grafo.getAdyacentes(uId)) {
                if (!a.isActiva()) continue;
                int v = grafo.getIndiceNodo(a.getDestino());
                residual[u][v] += a.getCapacidadMax();
            }
        }

        int[] padre = new int[n];
        int flujoMax = 0;

        // Mientras exista un camino de aumento en la red residual (BFS)
        while (bfsCaminoAumento(residual, s, t, padre)) {
            int flujoCamino = Integer.MAX_VALUE;
            for (int v = t; v != s; v = padre[v]) {
                int u = padre[v];
                flujoCamino = Math.min(flujoCamino, residual[u][v]);
            }

            // Actualizar capacidades residuales
            for (int v = t; v != s; v = padre[v]) {
                int u = padre[v];
                residual[u][v] -= flujoCamino;
                residual[v][u] += flujoCamino;
            }

            flujoMax += flujoCamino;
        }

        // Identificar aristas saturadas (residual == 0 en aristas activas con capacidad > 0)
        List<Arista> saturadas = new ArrayList<>();
        for (String uId : ids) {
            int u = grafo.getIndiceNodo(uId);
            for (Arista a : grafo.getAdyacentes(uId)) {
                if (!a.isActiva() || a.getCapacidadMax() <= 0) continue;
                int v = grafo.getIndiceNodo(a.getDestino());
                if (residual[u][v] == 0) {
                    saturadas.add(a);
                }
            }
        }

        return new ResultadoFlujo(flujoMax, saturadas);
    }

    private static boolean bfsCaminoAumento(int[][] residual, int s, int t, int[] padre) {
        int n = residual.length;
        boolean[] visitado = new boolean[n];
        Queue<Integer> cola = new LinkedList<>();

        cola.offer(s);
        visitado[s] = true;
        padre[s] = -1;

        while (!cola.isEmpty()) {
            int u = cola.poll();
            for (int v = 0; v < n; v++) {
                if (!visitado[v] && residual[u][v] > 0) {
                    padre[v] = u;
                    if (v == t) return true;
                    visitado[v] = true;
                    cola.offer(v);
                }
            }
        }
        return false;
    }
}