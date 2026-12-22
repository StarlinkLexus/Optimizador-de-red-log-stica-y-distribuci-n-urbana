package Vista;

import Algoritmos.*;
import Estructura.Grafo;
import IO.LectorCSV;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import Modelo.Arista;

public class VentanaPrincipal extends JFrame {
    private Grafo grafo;
    private PanelGrafo panelGrafo;
    private JComboBox<String> cmbOrigen;
    private JComboBox<String> cmbDestino;
    private JTextArea txtSalida;

    public VentanaPrincipal() {
        super("Optimizador de Red Logística - EDA II");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        construirInterfaz();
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

        // Panel Derecho: Botones de Algoritmos y Consola de Resultados
        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setPreferredSize(new Dimension(320, 0));

        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 5, 5));
        panelBotones.setBorder(BorderFactory.createTitledBorder("Módulo 1: Núcleo de Grafos"));

        JButton btnBFS = new JButton("BFS (Ruta con menos paradas)");
        JButton btnDFS = new JButton("DFS (Conectividad y Ciclos)");
        JButton btnMST = new JButton("MST - Kruskal (Red Troncal)");
        JButton btnLimpiar = new JButton("Limpiar Resaltado");

        panelBotones.add(btnBFS);
        panelBotones.add(btnDFS);
        panelBotones.add(btnMST);
        panelBotones.add(btnLimpiar);

        txtSalida = new JTextArea();
        txtSalida.setEditable(false);
        txtSalida.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtSalida);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados"));

        panelDerecho.add(panelBotones, BorderLayout.NORTH);
        panelDerecho.add(scroll, BorderLayout.CENTER);
        add(panelDerecho, BorderLayout.EAST);

        // Eventos
        btnCargar.addActionListener(e -> cargarArchivosCSV());
        btnBFS.addActionListener(e -> ejecutarBFS());
        btnDFS.addActionListener(e -> ejecutarDFS());
        btnMST.addActionListener(e -> ejecutarMST());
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
            for (String id : grafo.getListaIds()) {
                cmbOrigen.addItem(id);
                cmbDestino.addItem(id);
            }
            if (cmbDestino.getItemCount() > 1) {
                cmbDestino.setSelectedIndex(1);
            }
            panelGrafo.setGrafo(grafo);
            txtSalida.setText("Red cargada correctamente.\n"
                    + "Total de nodos: " + grafo.getListaIds().size() + "\n"
                    + "Listo para ejecutar algoritmos.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al leer data/nodos.csv o data/aristas.csv:\n" + ex.getMessage(),
                    "Error de Carga", JOptionPane.ERROR_MESSAGE);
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