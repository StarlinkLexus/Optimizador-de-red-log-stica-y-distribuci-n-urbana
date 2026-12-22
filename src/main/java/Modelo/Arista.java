package Modelo;

public class Arista {
    private String origen;
    private String destino;
    private double costoDistancia;
    private int capacidadMax;
    private boolean activa;

    public Arista(String origen, String destino, double costoDistancia, int capacidadMax, boolean activa) {
        this.origen = origen;
        this.destino = destino;
        this.costoDistancia = costoDistancia;
        this.capacidadMax = capacidadMax;
        this.activa = activa;
    }

    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public double getCostoDistancia() { return costoDistancia; }
    public int getCapacidadMax() { return capacidadMax; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    @Override
    public String toString() {
        return origen + " -> " + destino + " [Costo: " + costoDistancia + ", Cap: " + capacidadMax + ", Activa: " + activa + "]";
    }
}