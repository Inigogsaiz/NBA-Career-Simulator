package domain;

public class Temporada {

	private final int añoInicio;
	private final String equipo;
	private final double ovrInicial;
	private final int edadInicial;
	private double ovrFinal;

	private int partidosJugados;
	private int minutosTotales;
	private int puntosTotales;
	private int rebotesTotales;
	private int asistenciasTotales;
	private int robosTotales;
	private int taponesTotales;

	public Temporada(int añoInicio, String equipo, int edadInicial, double ovrInicial) {
		this.añoInicio = añoInicio;
		this.equipo = equipo;
		this.edadInicial = edadInicial;
		this.ovrInicial = ovrInicial;
		this.ovrFinal = ovrInicial;
	}

	public void registrarPartido(ResultadoPartido partido) {
		if (partido.getMinutos() == 0) return;

		partidosJugados++;
		minutosTotales += partido.getMinutos();
		puntosTotales += partido.getPuntos();
		rebotesTotales += partido.getRebotes();
		asistenciasTotales += partido.getAsistencias();
		robosTotales += partido.getRobos();
		taponesTotales += partido.getTapones();
	}

	public String getNombreTemporada() {
		return añoInicio + "/" + String.valueOf(añoInicio + 1).substring(2);
	}

	public String getEquipo() {
		return equipo;
	}

	public int getEdadInicial() {
		return edadInicial;
	}

	public double getOvrInicial() {
		return ovrInicial;
	}

	public double getOvrFinal() {
		return ovrFinal;
	}

	public void setOvrFinal(double ovrFinal) {
		this.ovrFinal = ovrFinal;
	}

	public int getPartidosJugados() {
		return partidosJugados;
	}

	public int getMinutosTotales() {
		return minutosTotales;
	}

	public int getPuntosTotales() {
		return puntosTotales;
	}

	public int getRebotesTotales() {
		return rebotesTotales;
	}

	public int getAsistenciasTotales() {
		return asistenciasTotales;
	}

	public int getRobosTotales() {
		return robosTotales;
	}

	public int getTaponesTotales() {
		return taponesTotales;
	}
}