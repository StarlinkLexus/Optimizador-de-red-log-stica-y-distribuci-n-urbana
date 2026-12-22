package Vista;

import Algoritmos.*;
import Estructura.Grafo;
import IO.LectorCSV;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Modelo.Arista;

public class VentanaPrincipal extends JFrame {
    private Grafo grafo;
    private PanelGrafo panelGrafo;
    private JComboBox<String> cmbOrigen;
    private JComboBox<String> cmbDestino;
    private JComboBox<String> cmbAristaOrigen;
    private JComboBox<String> cmbAristaDestino;
    private JTextArea txtSalida;
    private JTextArea txtListaAdy;
    private JTable tblMatrizAdy;
    private DefaultTableModel modeloMatriz;

    public VentanaPrincipal() {
        super("Optimizador de Red Logística");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        construirInterfaz();
        
        // Cargar el logo como ícono de la ventana
        java.net.URL logoUrl = getClass().getResource("/Logo-Red-Logistica-Algoritmos.png");
        if (logoUrl != null) {
            setIconImage(new ImageIcon(logoUrl).getImage());
        } else {
            System.err.println("No se encontró el logo en src/main/resources");
        }
    }

    private void construirInterfaz() {
        // Panel Superior: Carga de datos y selección de nodos
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton btnCargar = new JButton("Cargar CSV (data/)");
        cmbOrigen = new JComboBox<>();
        cmbDestino = new JComboBox<>();

        panelTop.add(btnCargar);
        panelTop.add(new JLabel("Origen:"));
        panelTop.add(cmbOrigen);
        panelTop.add(new JLabel("Destino:"));
        panelTop.add(cmbDestino);
        add(panelTop, BorderLayout.NORTH);

        // Panel Central: Visualización del Grafo
        panelGrafo = new PanelGrafo();
        panelGrafo.setBorder(BorderFactory.createTitledBorder("Mapa de la Red Logística (Azul=Bodega, Naranja=Centro, Gris=Entrega, Rojo=Inactiva)"));
        add(panelGrafo, BorderLayout.CENTER);

        // Panel Derecho: Botones de Módulos 1 y 2 + Contingencia + Resultados
        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setPreferredSize(new Dimension(360, 0));

        JPanel panelControles = new JPanel();
        panelControles.setLayout(new BoxLayout(panelControles, BoxLayout.Y_AXIS));

        // Módulo 1
        JPanel panelM1 = new JPanel(new GridLayout(3, 1, 4, 4));
        panelM1.setBorder(BorderFactory.createTitledBorder("Módulo 1: Núcleo de Grafos"));
        JButton btnBFS = new JButton("BFS (Ruta con menos paradas)");
        JButton btnDFS = new JButton("DFS (Conectividad y Ciclos)");
        JButton btnMST = new JButton("MST - Kruskal (Red Troncal)");
        panelM1.add(btnBFS);
        panelM1.add(btnDFS);
        panelM1.add(btnMST);

        // Módulo 2
        JPanel panelM2 = new JPanel(new GridLayout(2, 1, 4, 4));
        panelM2.setBorder(BorderFactory.createTitledBorder("Módulo 2: Rutas Óptimas y Flujo"));
        JButton btnDijkstra = new JButton("Dijkstra (Ruta de menor costo)");
        JButton btnFlujo = new JButton("Flujo Máximo (Edmonds-Karp)");
        panelM2.add(btnDijkstra);
        panelM2.add(btnFlujo);

        // Simulación de Contingencia Vial
        JPanel panelContingencia = new JPanel(new GridLayout(2, 1, 4, 4));
        panelContingencia.setBorder(BorderFactory.createTitledBorder("Simulación de Contingencia Vial"));
        JPanel filaCombos = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        cmbAristaOrigen = new JComboBox<>();
        cmbAristaDestino = new JComboBox<>();
        filaCombos.add(new JLabel("De:"));
        filaCombos.add(cmbAristaOrigen);
        filaCombos.add(new JLabel("A:"));
        filaCombos.add(cmbAristaDestino);

        JPanel filaBotonesVial = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        JButton btnCerrarVia = new JButton("Cerrar Vía");
        JButton btnAbrirVia = new JButton("Reabrir Vía");
        JButton btnLimpiar = new JButton("Limpiar");
        filaBotonesVial.add(btnCerrarVia);
        filaBotonesVial.add(btnAbrirVia);
        filaBotonesVial.add(btnLimpiar);

        panelContingencia.add(filaCombos);
        panelContingencia.add(filaBotonesVial);

        panelControles.add(panelM1);
        panelControles.add(panelM2);
        panelControles.add(panelContingencia);

        txtSalida = new JTextArea();
        txtSalida.setEditable(false);
        txtSalida.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultados = new JScrollPane(txtSalida);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));

        panelDerecho.add(panelControles, BorderLayout.NORTH);
        panelDerecho.add(scrollResultados, BorderLayout.CENTER);
        add(panelDerecho, BorderLayout.EAST);

        // Panel Inferior: Pestañas de Estructuras (Lista y Matriz de Adyacencia)
        JTabbedPane pestanasEstructuras = new JTabbedPane();
        pestanasEstructuras.setPreferredSize(new Dimension(0, 210));

        txtListaAdy = new JTextArea();
        txtListaAdy.setEditable(false);
        txtListaAdy.setFont(new Font("Monospaced", Font.PLAIN, 12));
        pestanasEstructuras.addTab("Lista de Adyacencia (Principal)", new JScrollPane(txtListaAdy));

        modeloMatriz = new DefaultTableModel();
        tblMatrizAdy = new JTable(modeloMatriz);
        tblMatrizAdy.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblMatrizAdy.setFont(new Font("Monospaced", Font.PLAIN, 11));
        pestanasEstructuras.addTab("Matriz de Adyacencia (Contraste O(|V|²))", new JScrollPane(tblMatrizAdy));

        add(pestanasEstructuras, BorderLayout.SOUTH);

        // Eventos
        btnCargar.addActionListener(e -> cargarArchivosCSV());
        btnBFS.addActionListener(e -> ejecutarBFS());
        btnDFS.addActionListener(e -> ejecutarDFS());
        btnMST.addActionListener(e -> ejecutarMST());
        btnDijkstra.addActionListener(e -> ejecutarDijkstra());
        btnFlujo.addActionListener(e -> ejecutarEdmondsKarp());
        btnCerrarVia.addActionListener(e -> cambiarEstadoVia(false));
        btnAbrirVia.addActionListener(e -> cambiarEstadoVia(true));
        btnLimpiar.addActionListener(e -> {
            panelGrafo.limpiarResaltado();
            txtSalida.setText("");
        });
    }

    private void cargarArchivosCSV() {
        try {
            grafo = LectorCSV.cargarRed("data/nodos.csv", "data/aristas.csv");
            cmbOrigen.removeAllItems();
            cmbDestino.removeAllItems();
            cmbAristaOrigen.removeAllItems();
            cmbAristaDestino.removeAllItems();

            for (String id : grafo.getListaIds()) {
                cmbOrigen.addItem(id);
                cmbDestino.addItem(id);
                cmbAristaOrigen.addItem(id);
                cmbAristaDestino.addItem(id);
            }
            if (cmbDestino.getItemCount() > 4) {
                cmbDestino.setSelectedIndex(4); // P01 por defecto si existe
            } else if (cmbDestino.getItemCount() > 1) {
                cmbDestino.setSelectedIndex(1);
            }
            if (cmbAristaDestino.getItemCount() > 1) {
                cmbAristaDestino.setSelectedIndex(1);
            }

            panelGrafo.setGrafo(grafo);
            actualizarVistasEstructuras();

            txtSalida.setText("Red cargada correctamente.\n"
                    + "Total de nodos: " + grafo.getListaIds().size() + "\n"
                    + "Listo para ejecutar Módulo 1 y Módulo 2.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al leer data/nodos.csv o data/aristas.csv:\n" + ex.getMessage(),
                    "Error de Carga", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void actualizarVistasEstructuras() {
        if (grafo == null) return;

        txtListaAdy.setText(grafo.obtenerListaAdyacenciaTexto());

        List<String> ids = grafo.getListaIds();
        int n = ids.size();
        Arista[][] matriz = grafo.getMatrizAdyacencia();

        String[] columnas = new String[n + 1];
        columnas[0] = "Origen \\ Destino";
        for (int j = 0; j < n; j++) {
            columnas[j + 1] = ids.get(j);
        }

        Object[][] filas = new Object[n][n + 1];
        for (int i = 0; i < n; i++) {
            filas[i][0] = ids.get(i);
            for (int j = 0; j < n; j++) {
                Arista a = matriz[i][j];
                if (a == null) {
                    filas[i][j + 1] = "—";
                } else if (!a.isActiva()) {
                    filas[i][j + 1] = "INACT";
                } else {
                    filas[i][j + 1] = String.format("%.1f", a.getCostoDistancia());
                }
            }
        }

        modeloMatriz.setDataVector(filas, columnas);
        if (tblMatrizAdy.getColumnCount() > 0) {
            tblMatrizAdy.getColumnModel().getColumn(0).setPreferredWidth(110);
            for (int j = 1; j < tblMatrizAdy.getColumnCount(); j++) {
                tblMatrizAdy.getColumnModel().getColumn(j).setPreferredWidth(65);
            }
        }
    }

    private void ejecutarBFS() {
        if (!verificarGrafoCargado()) return;
        String origen = (String) cmbOrigen.getSelectedItem();
        String destino = (String) cmbDestino.getSelectedItem();

        List<String> ruta = BFS.rutaMenosParadas(grafo, origen, destino);
        panelGrafo.resaltarRuta(ruta);

        if (ruta.isEmpty()) {
            txtSalida.setText("BFS (" + origen + " -> " + destino + "):\nNo existe ruta activa válida.");
        } else {
            txtSalida.setText("BFS - Ruta con menos paradas:\n"
                    + String.join(" -> ", ruta) + "\n"
                    + "Total de saltos: " + (ruta.size() - 1));
        }
    }

    private void ejecutarDFS() {
        if (!verificarGrafoCargado()) return;
        String origen = (String) cmbOrigen.getSelectedItem();

        Set<String> alcanzables = DFS.nodosAlcanzables(grafo, origen);
        List<String> aislados = DFS.encontrarNodosNoAlcanzables(grafo, origen);
        boolean tieneCiclos = DFS.tieneCiclos(grafo);

        txtSalida.setText("DFS desde " + origen + ":\n"
                + "Alcanzables (" + alcanzables.size() + "): " + alcanzables + "\n"
                + "No alcanzables / Aislados (" + aislados.size() + "): " + aislados + "\n"
                + "¿La red tiene ciclos?: " + (tieneCiclos ? "SÍ" : "NO"));
    }

    private void ejecutarMST() {
        if (!verificarGrafoCargado()) return;
        MST.ResultadoMST res = MST.calcularKruskal(grafo);
        panelGrafo.resaltarMST(res.aristasMST);

        StringBuilder sb = new StringBuilder();
        sb.append("MST (Kruskal - Red Troncal):\n");
        sb.append(String.format("Costo Total: %.2f\n", res.costoTotal));
        sb.append("Aristas seleccionadas:\n");
        for (Arista a : res.aristasMST) {
            sb.append(String.format("  %s -- %s (Costo: %.1f)\n", a.getOrigen(), a.getDestino(), a.getCostoDistancia()));
        }
        txtSalida.setText(sb.toString());
    }

    private void ejecutarDijkstra() {
        if (!verificarGrafoCargado()) return;
        String origen = (String) cmbOrigen.getSelectedItem();
        String destino = (String) cmbDestino.getSelectedItem();

        Dijkstra.ResultadoDijkstra res = Dijkstra.calcularRutaOptima(grafo, origen, destino);
        panelGrafo.resaltarRuta(res.ruta);

        if (res.ruta.isEmpty()) {
            txtSalida.setText("Dijkstra (" + origen + " -> " + destino + "):\nNo existe ruta activa válida.");
        } else {
            txtSalida.setText("Dijkstra - Ruta de Menor Costo:\n"
                    + "Secuencia: " + String.join(" -> ", res.ruta) + "\n"
                    + String.format("Costo total acumulado: %.2f", res.costoTotal));
        }
    }

    private void ejecutarEdmondsKarp() {
        if (!verificarGrafoCargado()) return;
        String origen = (String) cmbOrigen.getSelectedItem();
        String destino = (String) cmbDestino.getSelectedItem();

        EdmondsKarp.ResultadoFlujo res = EdmondsKarp.calcularFlujoMaximo(grafo, origen, destino);
        panelGrafo.resaltarAristas(res.aristasSaturadas);

        StringBuilder sb = new StringBuilder();
        sb.append("Flujo Máximo (Edmonds-Karp):\n");
        sb.append(origen).append(" -> ").append(destino).append("\n");
        sb.append("Capacidad máxima simultánea: ").append(res.flujoMaximo).append("\n");
        sb.append("Aristas saturadas (cuellos de botella):\n");
        if (res.aristasSaturadas.isEmpty()) {
            sb.append("  (Ninguna o sin flujo)\n");
        } else {
            for (Arista a : res.aristasSaturadas) {
                sb.append(String.format("  %s -> %s (Cap: %d)\n", a.getOrigen(), a.getDestino(), a.getCapacidadMax()));
            }
        }
        txtSalida.setText(sb.toString());
    }

    private void cambiarEstadoVia(boolean activa) {
        if (!verificarGrafoCargado()) return;
        String u = (String) cmbAristaOrigen.getSelectedItem();
        String v = (String) cmbAristaDestino.getSelectedItem();

        boolean cambiado = grafo.cambiarEstadoArista(u, v, activa);
        if (cambiado) {
            actualizarVistasEstructuras();
            panelGrafo.repaint();
            txtSalida.setText("Contingencia Vial:\n"
                    + "Arista " + u + " -> " + v + " ahora está " + (activa ? "ACTIVA" : "CERRADA (INACTIVA)") + ".\n"
                    + "Vuelve a ejecutar Dijkstra o Flujo Máximo para ver el impacto.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "No existe una arista directa desde " + u + " hacia " + v + ".",
                    "Arista no encontrada", JOptionPane.WARNING_MESSAGE);
        }
    }

    private boolean verificarGrafoCargado() {
        if (grafo == null) {
            JOptionPane.showMessageDialog(this, "Primero haz clic en 'Cargar CSV (data/)'.");
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}