package Vista;

import Estructura.Grafo;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.JPanel;
import Modelo.*;

public class PanelGrafo extends JPanel {
    private Grafo grafo;
    private Map<String, Point> posiciones = new HashMap<>();
    private List<String> rutaResaltada = new ArrayList<>();
    private Set<String> aristasResaltadas = new HashSet<>(); // formato "origen->destino"
    private static final int RADIO_NODO = 22;

    public PanelGrafo() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 480));
    }

    public void setGrafo(Grafo grafo) {
        this.grafo = grafo;
        limpiarResaltado();
        calcularPosiciones();
        repaint();
    }

    public void limpiarResaltado() {
        rutaResaltada.clear();
        aristasResaltadas.clear();
        repaint();
    }

    public void resaltarRuta(List<String> ruta) {
        limpiarResaltado();
        if (ruta != null && ruta.size() > 1) {
            rutaResaltada.addAll(ruta);
            for (int i = 0; i < ruta.size() - 1; i++) {
                aristasResaltadas.add(ruta.get(i) + "->" + ruta.get(i + 1));
            }
        }
        repaint();
    }

    public void resaltarMST(List<Arista> aristasMST) {
        limpiarResaltado();
        if (aristasMST != null) {
            for (Arista a : aristasMST) {
                aristasResaltadas.add(a.getOrigen() + "->" + a.getDestino());
                aristasResaltadas.add(a.getDestino() + "->" + a.getOrigen());
            }
        }
        repaint();
    }

    private void calcularPosiciones() {
        posiciones.clear();
        if (grafo == null || grafo.getListaIds().isEmpty()) return;

        List<String> ids = grafo.getListaIds();
        int n = ids.size();
        int cx = Math.max(getWidth(), 600) / 2;
        int cy = Math.max(getHeight(), 450) / 2;
        int radio = Math.min(cx, cy) - 70;

        for (int i = 0; i < n; i++) {
            double angulo = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int) (radio * Math.cos(angulo));
            int y = cy + (int) (radio * Math.sin(angulo));
            posiciones.put(ids.get(i), new Point(x, y));
        }
    }

    /**
     * Dibuja una línea dirigida desde p1 hasta el borde del nodo en p2, con punta de flecha.
     */
    private void dibujarFlecha(Graphics2D g2, Point p1, Point p2, boolean activa, boolean resaltada) {
        double dx = p2.x - p1.x;
        double dy = p2.y - p1.y;
        double dist = Math.hypot(dx, dy);
        if (dist == 0) return;

        double ux = dx / dist;
        double uy = dy / dist;

        // Puntos recortados al borde de los círculos
        int x1 = (int) (p1.x + ux * RADIO_NODO);
        int y1 = (int) (p1.y + uy * RADIO_NODO);
        int x2 = (int) (p2.x - ux * RADIO_NODO);
        int y2 = (int) (p2.y - uy * RADIO_NODO);

        // Estilo de línea
        if (!activa) {
            g2.setColor(new Color(220, 53, 69)); // Rojo punteado (inactiva)
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
        } else if (resaltada) {
            g2.setColor(new Color(40, 167, 69)); // Verde resaltado
            g2.setStroke(new BasicStroke(3.2f));
        } else {
            g2.setColor(new Color(140, 150, 160));
            g2.setStroke(new BasicStroke(1.5f));
        }

        g2.drawLine(x1, y1, x2, y2);

        // Punta de flecha (triángulo relleno)
        double angulo = Math.atan2(dy, dx);
        int largoFlecha = resaltada ? 12 : 9;
        double apertura = Math.toRadians(28);

        int fx1 = (int) (x2 - largoFlecha * Math.cos(angulo - apertura));
        int fy1 = (int) (y2 - largoFlecha * Math.sin(angulo - apertura));
        int fx2 = (int) (x2 - largoFlecha * Math.cos(angulo + apertura));
        int fy2 = (int) (y2 - largoFlecha * Math.sin(angulo + apertura));

        g2.setStroke(new BasicStroke(1.0f));
        Polygon punta = new Polygon(new int[]{x2, fx1, fx2}, new int[]{y2, fy1, fy2}, 3);
        g2.fillPolygon(punta);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grafo == null) {
            g.setColor(Color.GRAY);
            g.drawString("Carga los archivos CSV para visualizar la red logística.", 20, 30);
            return;
        }

        if (posiciones.size() != grafo.getListaIds().size()) {
            calcularPosiciones();
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Dibujar aristas dirigidas (con flechas)
        for (String idOrigen : grafo.getListaIds()) {
            Point p1 = posiciones.get(idOrigen);
            for (Arista a : grafo.getAdyacentes(idOrigen)) {
                Point p2 = posiciones.get(a.getDestino());
                if (p1 == null || p2 == null) continue;

                boolean resaltada = aristasResaltadas.contains(a.getOrigen() + "->" + a.getDestino());
                dibujarFlecha(g2, p1, p2, a.isActiva(), resaltada);

                // Etiqueta de costo ligeramente desplazada para mejor lectura
                int mx = (p1.x + p2.x) / 2;
                int my = (p1.y + p2.y) / 2;
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.setColor(resaltada ? new Color(25, 110, 45) : (!a.isActiva() ? new Color(180, 40, 50) : Color.DARK_GRAY));
                g2.drawString(String.format("%.1f", a.getCostoDistancia()), mx + 4, my - 4);
            }
        }

        // 2. Dibujar nodos
        for (String id : grafo.getListaIds()) {
            Point p = posiciones.get(id);
            Nodo nodo = grafo.getNodos().get(id);
            if (p == null || nodo == null) continue;

            Color colorNodo;
            switch (nodo.getTipo().toLowerCase()) {
                case "bodega":
                    colorNodo = new Color(30, 115, 190); // Azul
                    break;
                case "centro":
                    colorNodo = new Color(240, 155, 30); // Naranja
                    break;
                default:
                    colorNodo = new Color(108, 117, 125); // Gris
                    break;
            }

            g2.setColor(colorNodo);
            g2.fillOval(p.x - RADIO_NODO, p.y - RADIO_NODO, 2 * RADIO_NODO, 2 * RADIO_NODO);

            g2.setColor(rutaResaltada.contains(id) ? new Color(40, 167, 69) : Color.BLACK);
            g2.setStroke(new BasicStroke(rutaResaltada.contains(id) ? 3f : 1.5f));
            g2.drawOval(p.x - RADIO_NODO, p.y - RADIO_NODO, 2 * RADIO_NODO, 2 * RADIO_NODO);

            // ID dentro del nodo
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tx = p.x - fm.stringWidth(id) / 2;
            int ty = p.y + fm.getAscent() / 2 - 2;
            g2.drawString(id, tx, ty);
        }
    }
}