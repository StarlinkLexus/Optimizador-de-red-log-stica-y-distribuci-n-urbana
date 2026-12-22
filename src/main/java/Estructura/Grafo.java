package Estructura;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import Modelo.Arista;
import Modelo.Nodo;

public class Grafo {
    // Mapeo de ID de nodo -> objeto Nodo e índice entero para la matriz
    private final Map<String, Nodo> nodos;
    private final Map<String, Integer> indiceNodos;
    private final List<String> listaIds;

    // 1. Estructura principal: Lista de adyacencia propia
    private final Map<String, List<Arista>> listaAdyacencia;

    // 2. Estructura secundaria de contraste: Matriz de adyacencia
    private Arista[][] matrizAdyacencia;

    public Grafo() {
        this.nodos = new LinkedHashMap<>();
        this.indiceNodos = new HashMap<>();
        this.listaIds = new ArrayList<>();
        this.listaAdyacencia = new LinkedHashMap<>();
    }

    public void agregarNodo(Nodo nodo) {
        if (!nodos.containsKey(nodo.getId())) {
            int nuevoIndice = listaIds.size();
            nodos.put(nodo.getId(), nodo);
            indiceNodos.put(nodo.getId(), nuevoIndice);
            listaIds.add(nodo.getId());
            listaAdyacencia.put(nodo.getId(), new ArrayList<>());
        }
    }

    // Inicializa la matriz una vez cargados todos los nodos
    public void inicializarMatriz() {
        int n = nodos.size();
        matrizAdyacencia = new Arista[n][n];
    }

    public void agregarArista(Arista arista) {
        if (!nodos.containsKey(arista.getOrigen()) || !nodos.containsKey(arista.getDestino())) {
            throw new IllegalArgumentException("Nodo origen o destino no existe: " + arista);
        }
        // Agregar a Lista de Adyacencia
        listaAdyacencia.get(arista.getOrigen()).add(arista);

        // Agregar a Matriz de Adyacencia (si ya fue inicializada)
        if (matrizAdyacencia != null) {
            int i = indiceNodos.get(arista.getOrigen());
            int j = indiceNodos.get(arista.getDestino());
            matrizAdyacencia[i][j] = arista;
        }
    }

    // Habilitar o deshabilitar arista dinámicamente (Contingencia vial - Módulo 2)
    public boolean cambiarEstadoArista(String origen, String destino, boolean activa) {
        List<Arista> adyacentes = listaAdyacencia.get(origen);
        if (adyacentes != null) {
            for (Arista a : adyacentes) {
                if (a.getDestino().equals(destino)) {
                    a.setActiva(activa);
                    return true;
                }
            }
        }
        return false;
    }

    public List<Arista> getAdyacentes(String idNodo) {
        return listaAdyacencia.getOrDefault(idNodo, new ArrayList<>());
    }

    public Map<String, Nodo> getNodos() { return nodos; }
    public List<String> getListaIds() { return listaIds; }
    public Arista[][] getMatrizAdyacencia() { return matrizAdyacencia; }
    public Integer getIndiceNodo(String id) { return indiceNodos.get(id); }
    
    /**
     * Genera una representación en texto de la Lista de Adyacencia (O(|V| + |E|)).
     */
    public String obtenerListaAdyacenciaTexto() {
        StringBuilder sb = new StringBuilder();
        for (String id : listaIds) {
            sb.append(id).append(" -> ");
            List<Arista> ady = listaAdyacencia.get(id);
            if (ady == null || ady.isEmpty()) {
                sb.append("(sin salidas)");
            } else {
                for (int i = 0; i < ady.size(); i++) {
                    Arista a = ady.get(i);
                    String estado = a.isActiva() ? "" : " [INACTIVA]";
                    sb.append(String.format("%s(c:%.1f, cap:%d)%s",
                            a.getDestino(), a.getCostoDistancia(), a.getCapacidadMax(), estado));
                    if (i < ady.size() - 1) {
                        sb.append(", ");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
