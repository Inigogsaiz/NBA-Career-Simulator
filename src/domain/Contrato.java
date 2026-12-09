package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Contrato {

	private int id;
	private int idPartida;
	private String equipo;
	private String liga;
	private double salarioAnual;
	private int duracionAnios;
	private int aniosRestantes;
	private String rol;
	private int temporadaInicio;
	private boolean activo;

	public Contrato(int id, int idPartida, String equipo, String liga, double salarioAnual,
			int duracionAnios, int aniosRestantes, String rol, int temporadaInicio, boolean activo) {
		this.id = id;
		this.idPartida = idPartida;
		this.equipo = equipo;
		this.liga = liga;
		this.salarioAnual = salarioAnual;
		this.duracionAnios = duracionAnios;
		this.aniosRestantes = aniosRestantes;
		this.rol = rol;
		this.temporadaInicio = temporadaInicio;
		this.activo = activo;
	}

	public Contrato(int idPartida, String equipo, String liga, double salarioAnual,
			int duracionAnios, String rol, int temporadaInicio) {
		this(0, idPartida, equipo, liga, salarioAnual, duracionAnios, duracionAnios, rol, temporadaInicio, true);
	}

	public static Contrato crearContratoRookie(int idPartida, String equipo, int temporadaInicio) {
		return new Contrato(idPartida, equipo, "NBA", 4.8, 3, "Rotación", temporadaInicio);
	}

	public static List<Contrato> generarOfertas(int idPartida, String equipoActual, double ovrActual,
			int edadActual, int temporadaInicio) {
		Random random = new Random();
		List<Contrato> ofertas = new ArrayList<>();

		List<String> equiposNBA = new ArrayList<>();
		Collections.addAll(equiposNBA,
				"Boston Celtics", "Oklahoma City Thunder", "Denver Nuggets",
				"Los Angeles Lakers", "New York Knicks", "Cleveland Cavaliers",
				"Miami Heat", "Golden State Warriors", "San Antonio Spurs", "Dallas Mavericks");
		Collections.shuffle(equiposNBA, random);

		String[] equiposEuropa = {
			"Real Madrid", "FC Barcelona", "Olympiacos", "Fenerbahçe", "Panathinaikos"
		};

		// Si tiene buen OVR o es joven con proyección, recibe ofertas principales de NBA
		int numOfertasNBA = ovrActual >= 73 ? 3 : 2;
		for (int i = 0; i < numOfertasNBA; i++) {
			String equipo = (i == 0 && equipoActual != null && !esEquipoEuropeo(equipoActual) && random.nextBoolean())
					? equipoActual
					: equiposNBA.get(i);

			String rol = calcularRolNBA(ovrActual);
			double salario = calcularSalarioNBA(ovrActual, random);
			int duracion = calcularDuracion(edadActual, random);

			ofertas.add(new Contrato(idPartida, equipo, "NBA", salario, duracion, rol, temporadaInicio));
		}

		// Si no logra consolidarse en la NBA o busca rol protagonista fuera, llegan ofertas de Europa
		if (ovrActual < 78 || edadActual >= 32) {
			String equipoEuropa = equiposEuropa[random.nextInt(equiposEuropa.length)];
			String rolEuropa = ovrActual >= 72 ? "Estrella" : "Titular";
			double salarioEuropa = Math.round((1.4 + Math.max(0, ovrActual - 65) * 0.18 + random.nextDouble() * 0.8) * 10.0) / 10.0;
			int duracionEuropa = 1 + random.nextInt(3);

			ofertas.add(new Contrato(idPartida, equipoEuropa, "Europa", salarioEuropa, duracionEuropa, rolEuropa, temporadaInicio));
		}

		return ofertas;
	}

	public static boolean esEquipoEuropeo(String equipo) {
		if (equipo == null) {
			return false;
		}
		return equipo.equals("Real Madrid") || equipo.equals("FC Barcelona")
				|| equipo.equals("Olympiacos") || equipo.equals("Fenerbahçe")
				|| equipo.equals("Panathinaikos");
	}

	private static String calcularRolNBA(double ovr) {
		if (ovr >= 88) return "Estrella";
		if (ovr >= 80) return "Titular";
		if (ovr >= 74) return "Sexto Hombre";
		return "Rotación";
	}

	private static double calcularSalarioNBA(double ovr, Random random) {
		double base;
		if (ovr >= 88) {
			base = 38.0 + random.nextDouble() * 16.0;
		} else if (ovr >= 80) {
			base = 18.0 + random.nextDouble() * 14.0;
		} else if (ovr >= 74) {
			base = 7.5 + random.nextDouble() * 7.5;
		} else {
			base = 2.2 + random.nextDouble() * 3.5;
		}
		return Math.round(base * 10.0) / 10.0;
	}

	private static int calcularDuracion(int edad, Random random) {
		if (edad >= 34) {
			return 1 + random.nextInt(2);
		}
		return 2 + random.nextInt(3);
	}

	public void consumirTemporada() {
		if (aniosRestantes > 0) {
			aniosRestantes--;
		}
		if (aniosRestantes == 0) {
			activo = false;
		}
	}

	public String getSalarioFormateado() {
		return String.format("%.1fM $/año", salarioAnual);
	}

	public String getDuracionFormateada() {
		return duracionAnios + (duracionAnios == 1 ? " año" : " años");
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

	public String getEquipo() {
		return equipo;
	}

	public void setEquipo(String equipo) {
		this.equipo = equipo;
	}

	public String getLiga() {
		return liga;
	}

	public void setLiga(String liga) {
		this.liga = liga;
	}

	public double getSalarioAnual() {
		return salarioAnual;
	}

	public int getDuracionAnios() {
		return duracionAnios;
	}

	public int getAniosRestantes() {
		return aniosRestantes;
	}

	public void setAniosRestantes(int aniosRestantes) {
		this.aniosRestantes = aniosRestantes;
	}

	public String getRol() {
		return rol;
	}

	public int getTemporadaInicio() {
		return temporadaInicio;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}
}