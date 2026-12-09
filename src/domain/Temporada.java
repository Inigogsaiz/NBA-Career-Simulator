package domain;

public class Temporada {

	private final int anioInicio;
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

	public Temporada(int anioInicio, String equipo, int edadInicial, double ovrInicial) {
		this.anioInicio = anioInicio;
		this.equipo = equipo;
		this.edadInicial = edadInicial;
		this.ovrInicial = ovrInicial;
		this.ovrFinal = ovrInicial;
	}
	
	public Temporada(int anioInicio, String equipo, int edadInicial, double ovrInicial,
			double ovrFinal, int partidosJugados, int minutosTotales, int puntosTotales,
			int rebotesTotales, int asistenciasTotales, int robosTotales, int taponesTotales) {

		this(anioInicio, equipo, edadInicial, ovrInicial);
		this.ovrFinal = ovrFinal;
		this.partidosJugados = partidosJugados;
		this.minutosTotales = minutosTotales;
		this.puntosTotales = puntosTotales;
		this.rebotesTotales = rebotesTotales;
		this.asistenciasTotales = asistenciasTotales;
		this.robosTotales = robosTotales;
		this.taponesTotales = taponesTotales;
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
	
	public int getAnioInicio() {
		return anioInicio;
	}

	public String getNombreTemporada() {
		return anioInicio + "/" + String.valueOf(anioInicio + 1).substring(2);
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