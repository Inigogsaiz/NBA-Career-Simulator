package domain;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Retirada {

	private int idPartida;
	private int anioRetirada;
	private int edadRetirada;
	private String tipoRetirada;
	private String resumenCarrera;
	private String estadisticas;

	public Retirada(int idPartida, int anioRetirada, int edadRetirada,
			String tipoRetirada, String resumenCarrera, String estadisticas) {
		this.idPartida = idPartida;
		this.anioRetirada = anioRetirada;
		this.edadRetirada = edadRetirada;
		this.tipoRetirada = tipoRetirada;
		this.resumenCarrera = resumenCarrera;
		this.estadisticas = estadisticas;
	}

	public static Retirada generarDesdeHistorial(int idPartida, String nombreJugador, String equipoActual,
			int edadActual, double ovrActual, int anioActual, List<Temporada> temporadas, boolean forzadaPorEdad) {
		int totalTemporadas = temporadas.size();
		int totalPartidos = 0;
		int totalPuntos = 0;
		int totalRebotes = 0;
		int totalAsistencias = 0;
		double maxOvr = ovrActual;
		Set<String> equipos = new LinkedHashSet<>();

		for (Temporada t : temporadas) {
			totalPartidos += t.getPartidosJugados();
			totalPuntos += t.getPuntosTotales();
			totalRebotes += t.getRebotesTotales();
			totalAsistencias += t.getAsistenciasTotales();
			if (t.getOvrFinal() > maxOvr) {
				maxOvr = t.getOvrFinal();
			}
			equipos.add(t.getEquipo());
		}

		if (equipos.isEmpty() && equipoActual != null) {
			equipos.add(equipoActual);
		}

		String tipo;
		if (totalTemporadas >= 12 && maxOvr >= 85) {
			tipo = "Leyenda del Baloncesto";
		} else if (forzadaPorEdad) {
			tipo = "Fin de ciclo por edad";
		} else if (totalTemporadas >= 8) {
			tipo = "Veterano consolidado";
		} else {
			tipo = "Retirada anticipada";
		}

		String resumen = nombreJugador + " cuelga las botas a los " + edadActual + " años tras disputar "
				+ totalTemporadas + (totalTemporadas == 1 ? " temporada" : " temporadas")
				+ " como profesional. Su último equipo fue " + equipoActual + ".";

		double ppp = totalPartidos > 0 ? Math.round(((double) totalPuntos / totalPartidos) * 10.0) / 10.0 : 0.0;
		double rpp = totalPartidos > 0 ? Math.round(((double) totalRebotes / totalPartidos) * 10.0) / 10.0 : 0.0;
		double app = totalPartidos > 0 ? Math.round(((double) totalAsistencias / totalPartidos) * 10.0) / 10.0 : 0.0;

		String stats = "Temporadas: " + totalTemporadas
				+ "\nPartidos jugados: " + totalPartidos
				+ "\nPuntos totales: " + totalPuntos + " (" + ppp + " PPP)"
				+ "\nRebotes totales: " + totalRebotes + " (" + rpp + " RPP)"
				+ "\nAsistencias totales: " + totalAsistencias + " (" + app + " APP)"
				+ "\nMejor OVR alcanzado: " + Math.round(maxOvr)
				+ "\nEquipos: " + String.join(", ", equipos);

		return new Retirada(idPartida, anioActual, edadActual, tipo, resumen, stats);
	}

	public int getIdPartida() {
		return idPartida;
	}

	public int getAnioRetirada() {
		return anioRetirada;
	}

	public int getEdadRetirada() {
		return edadRetirada;
	}

	public String getTipoRetirada() {
		return tipoRetirada;
	}

	public String getResumenCarrera() {
		return resumenCarrera;
	}

	public String getEstadisticas() {
		return estadisticas;
	}
}