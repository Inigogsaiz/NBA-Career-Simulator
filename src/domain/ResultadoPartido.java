package domain;

public class ResultadoPartido {

	private final int minutos;
	private final int puntos;
	private final int partidosDeBajaPendientes;

	public ResultadoPartido(int minutos, int puntos, int partidosDeBajaPendientes) {
		this.minutos = minutos;
		this.puntos = puntos;
		this.partidosDeBajaPendientes = partidosDeBajaPendientes;
	}

	public int getMinutos() {
		return minutos;
	}

	public int getPuntos() {
		return puntos;
	}

	public int getPartidosDeBajaPendientes() {
		return partidosDeBajaPendientes;
	}
}