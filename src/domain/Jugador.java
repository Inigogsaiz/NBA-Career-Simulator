package domain;

public class Jugador {
    private String nombre;
    private String equipo;
    private String posicion;
    private int ovr;

    public Jugador(String nombre, String equipo, String posicion, int ovr) {
        this.nombre = nombre;
        this.equipo = equipo;
        this.posicion = posicion;
        this.ovr = ovr;
    }

    public String getNombre() { return nombre; }
    public String getEquipo() { return equipo; }
    public String getPosicion() { return posicion; }
    public int getOvr() { return ovr; }
}