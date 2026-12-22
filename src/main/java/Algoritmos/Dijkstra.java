package Algoritmos;

import Estructura.Grafo;
import java.util.*;
import Modelo.Arista;

public class Dijkstra {

    public static class ResultadoDijkstra {
        public final List<String> ruta;
        public final double costoTotal;

        public ResultadoDijkstra(List<String> ruta, double costoTotal) {
            this.ruta = ruta;
            this.costoTotal = costoTotal;
        }
    }

    private static class Estado implements Comparable<Estado> {
        String id;
        double distancia;

        Estado(String id, double distancia) {
            this.id = id;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(Estado otro) {
            return Double.compare(this.distancia, otro.distancia);
        }
    }

    /**
     * Calcula la ruta de menor costo/distancia entre origen y destino usando Dijkstra.
     * Solo considera aristas activas.
     */
    public static ResultadoDijkstra calcularRutaOptima(Grafo grafo, String origen, String destino) {
        if (!grafo.getNodos().containsKey(origen) || !grafo.getNodos().containsKey(destino)) {
            return new ResultadoDijkstra(new ArrayList<>(), Double.POSITIVE_INFINITY);
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> predecesor = new HashMap<>();
        Set<String> visitados = new HashSet<>();

        for (String id : grafo.getListaIds()) {
            dist.put(id, Double.POSITIVE_INFINITY);
        }
        dist.put(origen, 0.0);

        PriorityQueue<Estado> pq = new PriorityQueue<>();
        pq.offer(new Estado(origen, 0.0));

        while (!pq.isEmpty()) {
            Estado actual = pq.poll();
            String u = actual.id;

            if (visitados.contains(u)) continue;
            visitados.add(u);

            if (u.equals(destino)) break;

            for (Arista a : grafo.getAdyacentes(u)) {
                if (!a.isActiva()) continue; // Ignora aristas cerradas por contingencia

                String v = a.getDestino();
                double nuevaDist = dist.get(u) + a.getCostoDistancia();

                if (nuevaDist < dist.get(v)) {
                    dist.put(v, nuevaDist);
                    predecesor.put(v, u);
                    pq.offer(new Estado(v, nuevaDist));
                }
            }
        }

        if (dist.get(destino) == Double.POSITIVE_INFINITY) {
            return new ResultadoDijkstra(new ArrayList<>(), Double.POSITIVE_INFINITY);
        }

        // Reconstrucción exacta de la secuencia de nodos
        List<String> ruta = new ArrayList<>();
        for (String paso = destino; paso != null; paso = predecesor.get(paso)) {
            ruta.add(paso);
        }
        Collections.reverse(ruta);

        return new ResultadoDijkstra(ruta, dist.get(destino));
    }
}