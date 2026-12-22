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

    public void resaltarAristas(List<Arista> aristas) {
        limpiarResaltado();
        if (aristas != null) {
            for (Arista a : aristas) {
                aristasResaltadas.add(a.getOrigen() + "->" + a.getDestino());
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
     * Dibuja una arista dirigida (recta o curva si existe la arista inversa) con punta de flecha y etiqueta.
     */
    private void dibujarAristaDirigida(Graphics2D g2, Point p1, Point p2, Arista a, boolean resaltada, boolean tieneInversa) {
        double dx = p2.x - p1.x;
        double dy = p2.y - p1.y;
        double dist = Math.hypot(dx, dy);
        if (dist == 0) return;

        // Vector unitario y vector perpendicular (para curvar si es bidireccional)
        double ux = dx / dist;
        double uy = dy / dist;
        double nx = -uy;
        double ny = ux;

        double curvatura = tieneInversa ? 26.0 : 0.0;

        // Punto de control en el medio, desplazado perpendicularmente
        double cx = (p1.x + p2.x) / 2.0 + nx * curvatura;
        double cy = (p1.y + p2.y) / 2.0 + ny * curvatura;

        // Recortar inicio y fin al borde de los círculos
        double dx1 = cx - p1.x, dy1 = cy - p1.y;
        double d1 = Math.hypot(dx1, dy1);
        double x1 = p1.x + (dx1 / d1) * RADIO_NODO;
        double y1 = p1.y + (dy1 / d1) * RADIO_NODO;

        double dx2 = p2.x - cx, dy2 = p2.y - cy;
        double d2 = Math.hypot(dx2, dy2);
        double x2 = p2.x - (dx2 / d2) * RADIO_NODO;
        double y2 = p2.y - (dy2 / d2) * RADIO_NODO;

        // Estilo de línea
        if (!a.isActiva()) {
            g2.setColor(new Color(220, 53, 69)); // Rojo punteado (inactiva)
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
        } else if (resaltada) {
            g2.setColor(new Color(40, 167, 69)); // Verde resaltado
            g2.setStroke(new BasicStroke(3.2f));
        } else {
            g2.setColor(new Color(140, 150, 160));
            g2.setStroke(new BasicStroke(1.5f));
        }

        // Dibujar curva o recta
        java.awt.geom.QuadCurve2D q = new java.awt.geom.QuadCurve2D.Double(x1, y1, cx, cy, x2, y2);
        g2.draw(q);

        // Punta de flecha usando el ángulo tangente al llegar al destino
        double angulo = Math.atan2(dy2, dx2);
        int largoFlecha = resaltada ? 12 : 9;
        double apertura = Math.toRadians(28);

        int fx1 = (int) (x2 - largoFlecha * Math.cos(angulo - apertura));
        int fy1 = (int) (y2 - largoFlecha * Math.sin(angulo - apertura));
        int fx2 = (int) (x2 - largoFlecha * Math.cos(angulo + apertura));
        int fy2 = (int) (y2 - largoFlecha * Math.sin(angulo + apertura));

        g2.setStroke(new BasicStroke(1.0f));
        Polygon punta = new Polygon(new int[]{(int) x2, fx1, fx2}, new int[]{(int) y2, fy1, fy2}, 3);
        g2.fillPolygon(punta);

        // Etiqueta de costo en el vértice de la curva (t = 0.5)
        double lx = 0.25 * x1 + 0.5 * cx + 0.25 * x2;
        double ly = 0.25 * y1 + 0.5 * cy + 0.25 * y2;
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(resaltada ? new Color(25, 110, 45) : (!a.isActiva() ? new Color(180, 40, 50) : Color.DARK_GRAY));
        g2.drawString(String.format("%.1f", a.getCostoDistancia()), (int) lx + 2, (int) ly - 2);
    }

    private boolean existeAristaInversa(String origen, String destino) {
        for (Arista a : grafo.getAdyacentes(destino)) {
            if (a.getDestino().equals(origen)) {
                return true;
            }
        }
        return false;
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

        // 1. Dibujar aristas dirigidas (curvadas si existe la arista inversa)
        for (String idOrigen : grafo.getListaIds()) {
            Point p1 = posiciones.get(idOrigen);
            for (Arista a : grafo.getAdyacentes(idOrigen)) {
                Point p2 = posiciones.get(a.getDestino());
                if (p1 == null || p2 == null) continue;

                boolean resaltada = aristasResaltadas.contains(a.getOrigen() + "->" + a.getDestino());
                boolean tieneInversa = existeAristaInversa(a.getOrigen(), a.getDestino());
                dibujarAristaDirigida(g2, p1, p2, a, resaltada, tieneInversa);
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