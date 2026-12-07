package domain;

public class Partida {

	private final int id;
	private final String nombreJugador;
	private final String equipoActual;
	private final int edadActual;
	private final double ovrActual;
	private final int potencial;
	private final int edadInicioMejora;
	private final boolean estancado;

	public Partida(int id, String nombreJugador, String equipoActual, int edadActual,
			double ovrActual, int potencial, int edadInicioMejora, boolean estancado) {
		this.id = id;
		this.nombreJugador = nombreJugador;
		this.equipoActual = equipoActual;
		this.edadActual = edadActual;
		this.ovrActual = ovrActual;
		this.potencial = potencial;
		this.edadInicioMejora = edadInicioMejora;
		this.estancado = estancado;
	}

	public int getId() {
		return id;
	}

	public String getNombreJugador() {
		return nombreJugador;
	}

	public String getEquipoActual() {
		return equipoActual;
	}

	public int getEdadActual() {
		return edadActual;
	}

	public double getOvrActual() {
		return ovrActual;
	}

	public int getPotencial() {
		return potencial;
	}

	public int getEdadInicioMejora() {
		return edadInicioMejora;
	}

	public boolean isEstancado() {
		return estancado;
	}
}