package domain;

public class ResultadoPartido {

	private final int minutos;
	private final int puntos;
	private final int rebotes;
	private final int asistencias;
	private final int robos;
	private final int tapones;
	private final int partidosDeBajaPendientes;

	public ResultadoPartido(int minutos, int puntos, int partidosDeBajaPendientes) {
		this(minutos, puntos, 0, 0, 0, 0, partidosDeBajaPendientes);
	}

	public ResultadoPartido(int minutos, int puntos, int rebotes, int asistencias,
			int robos, int tapones, int partidosDeBajaPendientes) {
		this.minutos = minutos;
		this.puntos = puntos;
		this.rebotes = rebotes;
		this.asistencias = asistencias;
		this.robos = robos;
		this.tapones = tapones;
		this.partidosDeBajaPendientes = partidosDeBajaPendientes;
	}

	public int getMinutos() {
		return minutos;
	}

	public int getPuntos() {
		return puntos;
	}

	public int getRebotes() {
		return rebotes;
	}

	public int getAsistencias() {
		return asistencias;
	}

	public int getRobos() {
		return robos;
	}

	public int getTapones() {
		return tapones;
	}
	
	public int getPartidosDeBajaPendientes() {
		return partidosDeBajaPendientes;
	}
}