package algoritmos;

import Estructura.Grafo;
import java.util.*;
import Modelo.Arista;

public class MST {

    public static class ResultadoMST {
        public final List<Arista> aristasMST;
        public final double costoTotal;

        public ResultadoMST(List<Arista> aristasMST, double costoTotal) {
            this.aristasMST = aristasMST;
            this.costoTotal = costoTotal;
        }
    }

    // Estructura Union-Find propia (Disjoint Set Union)
    private static class UnionFind {
        private final Map<String, String> padre = new HashMap<>();

        public UnionFind(List<String> nodos) {
            for (String id : nodos) {
                padre.put(id, id);
            }
        }

        public String find(String x) {
            if (!padre.get(x).equals(x)) {
                padre.put(x, find(padre.get(x))); // Compresión de caminos
            }
            return padre.get(x);
        }

        public boolean union(String a, String b) {
            String raizA = find(a);
            String raizB = find(b);
            if (raizA.equals(raizB)) return false; // Ya están conectados (formaría ciclo)
            padre.put(raizA, raizB);
            return true;
        }
    }

    /**
     * Calcula el Árbol de Expansión Mínimo usando Kruskal (tratando las aristas activas como no dirigidas).
     */
    public static ResultadoMST calcularKruskal(Grafo grafo) {
        List<Arista> todasAristas = new ArrayList<>();
        for (String id : grafo.getListaIds()) {
            for (Arista a : grafo.getAdyacentes(id)) {
                if (a.isActiva()) {
                    todasAristas.add(a);
                }
            }
        }

        // Ordenar aristas por costo/distancia de menor a mayor
        todasAristas.sort(Comparator.comparingDouble(Arista::getCostoDistancia));

        UnionFind uf = new UnionFind(grafo.getListaIds());
        List<Arista> aristasMST = new ArrayList<>();
        double costoTotal = 0.0;

        for (Arista a : todasAristas) {
            if (uf.union(a.getOrigen(), a.getDestino())) {
                aristasMST.add(a);
                costoTotal += a.getCostoDistancia();
            }
        }

        return new ResultadoMST(aristasMST, costoTotal);
    }
}