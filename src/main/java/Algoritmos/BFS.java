package Algoritmos;

import Estructura.Grafo;
import java.util.*;
import Modelo.Arista;

public class BFS {

    /**
     * Calcula la ruta con menor número de paradas entre origen y destino (sin pesos).
     * Retorna una lista vacía si no existe ruta válida o alguno de los nodos no existe.
     */
    public static List<String> rutaMenosParadas(Grafo grafo, String origen, String destino) {
        if (!grafo.getNodos().containsKey(origen) || !grafo.getNodos().containsKey(destino)) {
            return new ArrayList<>();
        }
        if (origen.equals(destino)) {
            return Collections.singletonList(origen);
        }

        Queue<String> cola = new LinkedList<>();
        Set<String> visitados = new HashSet<>();
        Map<String, String> predecesor = new HashMap<>();

        cola.offer(origen);
        visitados.add(origen);

        boolean encontrado = false;

        while (!cola.isEmpty()) {
            String actual = cola.poll();

            for (Arista arista : grafo.getAdyacentes(actual)) {
                if (!arista.isActiva()) continue; // Ignora aristas deshabilitadas

                String vecino = arista.getDestino();
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    predecesor.put(vecino, actual);
                    cola.offer(vecino);

                    if (vecino.equals(destino)) {
                        encontrado = true;
                        break;
                    }
                }
            }
            if (encontrado) break;
        }

        // Reconstrucción de la ruta
        List<String> ruta = new ArrayList<>();
        if (!encontrado) {
            return ruta; // Caso borde: no hay ruta válida
        }

        for (String paso = destino; paso != null; paso = predecesor.get(paso)) {
            ruta.add(paso);
        }
        Collections.reverse(ruta);
        return ruta;
    }
}
