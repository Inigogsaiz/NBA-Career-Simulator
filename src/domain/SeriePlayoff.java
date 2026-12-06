package domain;

public class SeriePlayoff {
    private String ronda;
    private String equipoA;
    private String equipoB;
    private String resultado; // por ejemplo "4-1"

    public SeriePlayoff(String ronda, String equipoA, String equipoB, String resultado) {
        this.ronda = ronda;
        this.equipoA = equipoA;
        this.equipoB = equipoB;
        this.resultado = resultado;
    }

    public String getRonda() { return ronda; }
    public String getEquipoA() { return equipoA; }
    public String getEquipoB() { return equipoB; }
    public String getResultado() { return resultado; }
}