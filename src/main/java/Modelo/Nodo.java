package Modelo;

public class Nodo {
    private String id;
    private String nombre;
    private String tipo; // bodega | centro | punto_entrega

    public Nodo(String id, String nombre, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }

    @Override
    public String toString() {
        return id + " - " + nombre + " (" + tipo + ")";
    }
}