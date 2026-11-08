package domain;

public class Premio {
    private String nombre;
    private String ganador;

    public Premio(String nombre, String ganador) {
        this.nombre = nombre;
        this.ganador = ganador;
    }

    public String getNombre() { return nombre; }
    public String getGanador() { return ganador; }
}