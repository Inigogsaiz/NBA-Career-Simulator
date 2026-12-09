package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Traspaso {

	private int id;
	private int idPartida;
	private int anioInicio;
	private String equipoAnterior;
	private String equipoNuevo;
	private String detalles;

	public Traspaso(int id, int idPartida, int anioInicio, String equipoAnterior,
			String equipoNuevo, String detalles) {
		this.id = id;
		this.idPartida = idPartida;
		this.anioInicio = anioInicio;
		this.equipoAnterior = equipoAnterior;
		this.equipoNuevo = equipoNuevo;
		this.detalles = detalles;
	}

	public Traspaso(int idPartida, int anioInicio, String equipoAnterior, String equipoNuevo, String detalles) {
		this(0, idPartida, anioInicio, equipoAnterior, equipoNuevo, detalles);
	}

	public static Traspaso generarTraspaso(int idPartida, int anioInicio, String equipoActual,
			double ovrActual, boolean solicitadoPorJugador) {
		Random random = new Random();
		List<String> destinos = new ArrayList<>();
		Collections.addAll(destinos,
				"Boston Celtics", "Oklahoma City Thunder", "Denver Nuggets",
				"Los Angeles Lakers", "New York Knicks", "Cleveland Cavaliers",
				"Miami Heat", "Golden State Warriors", "San Antonio Spurs", "Dallas Mavericks");
		destinos.remove(equipoActual);
		String nuevoEquipo = destinos.get(random.nextInt(destinos.size()));

		String motivo;
		if (solicitadoPorJugador) {
			motivo = "La directiva de " + equipoActual + " ha aceptado tu petición de traspaso y te envía a "
					+ nuevoEquipo + " a cambio de dos futuras rondas del Draft y un jugador de rotación.";
		} else if (ovrActual >= 82) {
			motivo = nuevoEquipo + " buscaba una pieza clave para pelear por el anillo y ha cerrado un megatraspaso con "
					+ equipoActual + " incluyendo primeras rondas del Draft.";
		} else {
			motivo = equipoActual + " ha iniciado una reconstrucción y ha decidido traspasarte a "
					+ nuevoEquipo + " para equilibrar el límite salarial.";
		}

		return new Traspaso(idPartida, anioInicio, equipoActual, nuevoEquipo, motivo);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getIdPartida() {
		return idPartida;
	}

	public int getAnioInicio() {
		return anioInicio;
	}

	public String getEquipoAnterior() {
		return equipoAnterior;
	}

	public String getEquipoNuevo() {
		return equipoNuevo;
	}

	public String getDetalles() {
		return detalles;
	}
}