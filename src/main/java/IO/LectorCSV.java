package IO;

import Estructura.Grafo;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import Modelo.Arista;
import Modelo.Nodo;

public class LectorCSV {

    public static Grafo cargarRed(String rutaNodos, String rutaAristas) throws IOException {
        Grafo grafo = new Grafo();

        // 1. Leer nodos.csv
        try (BufferedReader br = new BufferedReader(new FileReader(rutaNodos))) {
            String linea = br.readLine(); // Saltar cabecera
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] partes = linea.split(",");
                String id = partes[0].trim();
                String nombre = partes[1].trim();
                String tipo = partes[2].trim();
                grafo.agregarNodo(new Nodo(id, nombre, tipo));
            }
        }

        // Inicializar matriz ahora que conocemos |V|
        grafo.inicializarMatriz();

        // 2. Leer aristas.csv
        try (BufferedReader br = new BufferedReader(new FileReader(rutaAristas))) {
            String linea = br.readLine(); // Saltar cabecera
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] partes = linea.split(",");
                String origen = partes[0].trim();
                String destino = partes[1].trim();
                double costo = Double.parseDouble(partes[2].trim());
                int capacidad = Integer.parseInt(partes[3].trim());
                boolean activa = Boolean.parseBoolean(partes[4].trim());
                grafo.agregarArista(new Arista(origen, destino, costo, capacidad, activa));
            }
        }

        return grafo;
    }
}