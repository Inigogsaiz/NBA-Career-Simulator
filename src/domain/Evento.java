package domain;

import java.util.Random;

public class Evento {

	private int id;
	private int idPartida;
	private int anioInicio;
	private String tipo;
	private String titulo;
	private String descripcion;
	private String[] opciones;
	private double[] impactosOvr;
	private String decisionTomada;
	private double impactoOvrAplicado;

	public Evento(int id, int idPartida, int anioInicio, String tipo, String titulo,
			String descripcion, String decisionTomada, double impactoOvrAplicado) {
		this.id = id;
		this.idPartida = idPartida;
		this.anioInicio = anioInicio;
		this.tipo = tipo;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.decisionTomada = decisionTomada;
		this.impactoOvrAplicado = impactoOvrAplicado;
		this.opciones = new String[0];
		this.impactosOvr = new double[0];
	}

	public Evento(int idPartida, int anioInicio, String tipo, String titulo, String descripcion,
			String[] opciones, double[] impactosOvr) {
		this.idPartida = idPartida;
		this.anioInicio = anioInicio;
		this.tipo = tipo;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.opciones = opciones;
		this.impactosOvr = impactosOvr;
		this.decisionTomada = "";
		this.impactoOvrAplicado = 0.0;
	}

	public static Evento generarEventoAleatorio(int idPartida, int anioInicio, int edad, double ovr, String equipo) {
		Random random = new Random();
		int caso = random.nextInt(5);

		switch (caso) {
		case 0:
			return new Evento(
					idPartida,
					anioInicio,
					"ENTRENAMIENTO",
					"Campus de verano privado",
					"Una antigua leyenda de la liga te invita a entrenar durante el verano antes de empezar la nueva temporada con " + equipo + ".",
					new String[] {
						"Aceptar entrenamiento intensivo (+1.2 OVR)",
						"Priorizar recuperación física (+0.4 OVR)",
						"Tomar vacaciones completas (-0.3 OVR)"
					},
					new double[] { 1.2, 0.4, -0.3 });
		case 1:
			return new Evento(
					idPartida,
					anioInicio,
					"VESTUARIO",
					"Tensión en el vestuario",
					"Tras una racha irregular en " + equipo + ", el entrenador te pide dar un paso al frente ante los medios y tus compañeros.",
					new String[] {
						"Asumir liderazgo y trabajar extra (+0.8 OVR)",
						"Mantener perfil bajo en el grupo (+0.2 OVR)",
						"Criticar el sistema táctico (-0.8 OVR)"
					},
					new double[] { 0.8, 0.2, -0.8 });
		case 2:
			return new Evento(
					idPartida,
					anioInicio,
					"LESION",
					"Molestias en la rodilla",
					"El cuerpo médico de " + equipo + " detecta sobrecarga muscular. Tienes que decidir cómo afrontar la pretemporada.",
					new String[] {
						"Seguir plan médico estricto (+0.3 OVR)",
						"Entrenar con precaución (0.0 OVR)",
						"Forzar al máximo sin descanso (-1.2 OVR)"
					},
					new double[] { 0.3, 0.0, -1.2 });
		case 3:
			return new Evento(
					idPartida,
					anioInicio,
					"PATROCINIO",
					"Campaña de marca deportiva",
					"Una marca internacional quiere convertirte en imagen de sus nuevas zapatillas. Exige viajes promocionales y sesiones de rodaje.",
					new String[] {
						"Rechazar actos y centrarte en la pista (+0.7 OVR)",
						"Equilibrar eventos y gimnasio (+0.1 OVR)",
						"Aceptar gira mundial completa (-0.6 OVR)"
					},
					new double[] { 0.7, 0.1, -0.6 });
		default:
			String contexto = (ovr < 75 && edad >= 22)
					? "Tu rol en " + equipo + " es limitado y un entrenador de desarrollo te propone cambiar tu mecánica de tiro."
					: "El cuerpo técnico de " + equipo + " confía en ti para ampliar tu repertorio ofensivo esta temporada.";
			return new Evento(
					idPartida,
					anioInicio,
					"DESARROLLO",
					"Ajuste táctico de temporada",
					contexto,
					new String[] {
						"Trabajar el tiro exterior (+1.0 OVR)",
						"Reforzar defensa y lectura de juego (+0.6 OVR)",
						"Mantener tu estilo actual (0.0 OVR)"
					},
					new double[] { 1.0, 0.6, 0.0 });
		}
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

	public String getTipo() {
		return tipo;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public String[] getOpciones() {
		return opciones;
	}

	public double[] getImpactosOvr() {
		return impactosOvr;
	}

	public String getDecisionTomada() {
		return decisionTomada;
	}

	public void setDecisionTomada(String decisionTomada) {
		this.decisionTomada = decisionTomada;
	}

	public double getImpactoOvrAplicado() {
		return impactoOvrAplicado;
	}

	public void setImpactoOvrAplicado(double impactoOvrAplicado) {
		this.impactoOvrAplicado = impactoOvrAplicado;
	}
}