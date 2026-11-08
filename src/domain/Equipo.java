package domain;

public class Equipo {
    private String nombre;
    private String conferencia; // "Este" u "Oeste"
    private int victorias;
    private int derrotas;

    public Equipo(String nombre, String conferencia, int victorias, int derrotas) {
        this.nombre = nombre;
        this.conferencia = conferencia;
        this.victorias = victorias;
        this.derrotas = derrotas;
    }

    public String getNombre() { return nombre; }
    public String getConferencia() { return conferencia; }
    public int getVictorias() { return victorias; }
    public int getDerrotas() { return derrotas; }
}
