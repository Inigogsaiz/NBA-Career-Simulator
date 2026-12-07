package domain;

import java.util.Random;

public class SimuladorCarrera {
	// IAG (herramienta: ChatGPT)
	// He pedido ayuda para diseñar e implementar el algoritmo que calcula cómo cambia
	// la media del jugador cada temporada según la edad, el potencial y los minutos jugados.
	
	private final Random r;

	public SimuladorCarrera() {
		r = new Random();
	}

	public SimuladorCarrera(long semilla) {
		r = new Random(semilla);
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

	private double variacion(double amplitud) {
		return (r.nextDouble() - r.nextDouble()) * amplitud;
	}
}