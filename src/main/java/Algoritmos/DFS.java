package algoritmos;

import Estructura.Grafo;
import java.util.*;
import Modelo.Arista;

public class DFS {

    /**
     * Retorna el conjunto de nodos alcanzables desde el origen usando DFS.
     */
    public static Set<String> nodosAlcanzables(Grafo grafo, String origen) {
        Set<String> visitados = new LinkedHashSet<>();
        if (!grafo.getNodos().containsKey(origen)) {
            return visitados;
        }
        dfsRecursivo(grafo, origen, visitados);
        return visitados;
    }

    private static void dfsRecursivo(Grafo grafo, String actual, Set<String> visitados) {
        visitados.add(actual);
        for (Arista arista : grafo.getAdyacentes(actual)) {
            if (!arista.isActiva()) continue;
            String vecino = arista.getDestino();
            if (!visitados.contains(vecino)) {
                dfsRecursivo(grafo, vecino, visitados);
            }
        }
    }

    /**
     * Identifica los nodos que no son alcanzables desde el nodo origen (nodos aislados o desconectados).
     */
    public static List<String> encontrarNodosNoAlcanzables(Grafo grafo, String origen) {
        Set<String> alcanzables = nodosAlcanzables(grafo, origen);
        List<String> noAlcanzables = new ArrayList<>();
        for (String id : grafo.getListaIds()) {
            if (!alcanzables.contains(id)) {
                noAlcanzables.add(id);
            }
        }
        return noAlcanzables;
    }

    /**
     * Detecta si el grafo dirigido contiene al menos un ciclo (usando 3 estados: 0=No visitado, 1=Visitando, 2=Visitado).
     */
    public static boolean tieneCiclos(Grafo grafo) {
        Map<String, Integer> estado = new HashMap<>();
        for (String id : grafo.getListaIds()) {
            estado.put(id, 0);
        }

        for (String id : grafo.getListaIds()) {
            if (estado.get(id) == 0) {
                if (dfsCiclo(grafo, id, estado)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dfsCiclo(Grafo grafo, String actual, Map<String, Integer> estado) {
        estado.put(actual, 1); // En pila de recursión

        for (Arista arista : grafo.getAdyacentes(actual)) {
            if (!arista.isActiva()) continue;
            String vecino = arista.getDestino();
            int estadoVecino = estado.getOrDefault(vecino, 0);

            if (estadoVecino == 1) {
                return true; // Arista de retroceso -> ciclo detectado
            }
            if (estadoVecino == 0 && dfsCiclo(grafo, vecino, estado)) {
                return true;
            }
        }

        estado.put(actual, 2); // Completado
        return false;
    }
}
