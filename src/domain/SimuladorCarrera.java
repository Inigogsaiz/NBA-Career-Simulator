package domain;

import java.util.Random;

public class SimuladorCarrera {
	// IAG (herramienta: ChatGPT)
	// Hemos pedido ayuda para diseñar e implementar el algoritmo que calcula cómo cambia
	// la media del jugador cada temporada según la edad, el potencial y los minutos jugados.
	
	private final Random r;

	public SimuladorCarrera() {
		r = new Random();
	}

	public SimuladorCarrera(long semilla) {
		r = new Random(semilla);
	}

	public int calcularPotencial(double ovrInicial) {
		int tirada = r.nextInt(100);
		int margen;

		if (tirada < 25) {
			margen = r.nextInt(4);
		} else if (tirada < 90) {
			margen = 4 + r.nextInt(12);
		} else {
			margen = 16 + r.nextInt(10);
		}

		return Math.min(99, (int) Math.ceil(ovrInicial) + margen);
	}

	public int calcularEdadInicioMejora(int edadActual) {
		return edadActual + r.nextInt(6);
	}
	
	public boolean calcularEstancamiento(int edad, int edadDespegue, boolean estancado) {
		boolean mejorEtapa = edad >= edadDespegue && edad < edadDespegue + 4;

		if (estancado) {
			int probabilidadVolverAMejorar = 12;
			if (mejorEtapa) probabilidadVolverAMejorar = 30;
			if (edad >= 29) probabilidadVolverAMejorar = 5;

			return r.nextInt(100) >= probabilidadVolverAMejorar;
		}

		int probabilidadEstancarse = 18;
		if (mejorEtapa) probabilidadEstancarse = 10;
		if (edad >= 29) probabilidadEstancarse = 35;

		return r.nextInt(100) < probabilidadEstancarse;
	}

	public double evolucionarOvr(double ovr, int potencial, int edad, int edadDespegue,
			boolean estancado, int minutosJugados) {

		double cambio;

		if (edad >= 32) {
			double bajada = Math.min(3.5, 0.6 + (edad - 32) * 0.35);
			cambio = -bajada + variacion(1.5);
		} else if (estancado) {
			cambio = variacion(1.2);
		} else {
			double margen = Math.max(0, potencial - ovr);
			double ritmo = 0.12;

			if (edad >= edadDespegue && edad < edadDespegue + 4) {
				ritmo = 0.30;
			} else if (edad >= edadDespegue + 4) {
				ritmo = 0.08;
			}

			if (edad >= 29) ritmo = 0.04;

			double experiencia = Math.min(1.0, Math.max(0, minutosJugados) / 1500.0);
			double mejora = margen * ritmo * (0.65 + 0.35 * experiencia);
			cambio = Math.min(6.0, mejora + variacion(1.5));
		}

		return Math.max(1.0, Math.min(potencial, ovr + cambio));
	}

	// IAG (herramienta: ChatGPT)
	// Hemos pedido ayuda para elegir las probabilidades y el cálculo de las estadisticas.
	
	public ResultadoPartido simularPartido(double ovr, int partidosDeBajaPendientes, String posicion, int rebote, int pase, int defensa) {
		if (partidosDeBajaPendientes > 0) {
			return new ResultadoPartido(0, 0, partidosDeBajaPendientes - 1);
		}

		// Participación
		double probabilidadJugar = 50 + (ovr - 60) * 1.5;
		probabilidadJugar = Math.max(5, Math.min(99, probabilidadJugar));

		if (r.nextDouble() * 100 >= probabilidadJugar) {
			return new ResultadoPartido(0, 0, 0);
		}

		// Minutos
		double minutosHabituales = 8 + (ovr - 60) * 0.8;
		minutosHabituales = Math.max(4, Math.min(36, minutosHabituales));

		int minutos = (int) Math.round(minutosHabituales + variacion(5));
		minutos = Math.max(1, minutos);

		// Puntos
		double puntosPorMinuto = 0.35 + (ovr - 60) * 0.012;
		puntosPorMinuto = Math.max(0.20, Math.min(0.85, puntosPorMinuto));

		int puntos = 0;
		for (int i = 0; i < minutos; i++) {
			if (r.nextDouble() < puntosPorMinuto / 2) {
				puntos += 1 + r.nextInt(3);
			}
		}

		boolean interior = "Pívot".equalsIgnoreCase(posicion) || "Ala-pívot".equalsIgnoreCase(posicion);
		boolean base = "Base".equalsIgnoreCase(posicion);

		double probRebote = 0.04 + rebote * 0.0015;
		double probAsistencia = 0.02 + pase * 0.0015;
		double probRobo = 0.008 + defensa * 0.0004;
		double probTapon = 0.002 + defensa * 0.00015;

		if (interior) {
			probRebote += 0.10;
			probTapon += 0.035;
		}

		if (base) probAsistencia += 0.07;

		int rebotes = calcularEstadistica(minutos, probRebote);
		int asistencias = calcularEstadistica(minutos, probAsistencia);
		int robos = calcularEstadistica(minutos, probRobo);
		int tapones = calcularEstadistica(minutos, probTapon);

		return new ResultadoPartido(minutos, puntos, rebotes, asistencias, robos, tapones, 0);
	}
	
	private int calcularEstadistica(int minutos, double probabilidadPorMinuto) {
		int total = 0;

		for (int i = 0; i < minutos; i++) {
			if (r.nextDouble() < probabilidadPorMinuto) total++;
		}

		return total;
	}
	
	private double variacion(double amplitud) {
		return (r.nextDouble() - r.nextDouble()) * amplitud;
	}
}