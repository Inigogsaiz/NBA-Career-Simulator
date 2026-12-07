package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import domain.Temporada;

public final class JPanelResumenCarrera extends JPanel {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	private JLabel lblNombre;
	private JLabel lblDatosJugador;
	private JLabel lblEquipo;
	private JLabel lblOVR;
	private JLabel lblPeriodo;
	private JLabel lblPuntos = new JLabel("-");
	private JLabel lblRebotes = new JLabel("-");
	private JLabel lblAsistencias = new JLabel("-");
	private JLabel lblRobos = new JLabel("-");
	private JLabel lblTapones = new JLabel("-");
	private JLabel lblMinutos = new JLabel("-");

	public JPanelResumenCarrera() {
		setLayout(new BorderLayout(0, 20));
		setBackground(COLOR_FONDO);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		add(crearFichaJugador(), BorderLayout.NORTH);

		// Estadísticas
		add(crearPanelEstadisticas(), BorderLayout.CENTER);

		lblPeriodo = new JLabel("Medias por partido - Sin temporadas completadas", SwingConstants.CENTER);
		lblPeriodo.setFont(new Font("Arial", Font.PLAIN, 13));
		lblPeriodo.setForeground(Color.LIGHT_GRAY);

		add(lblPeriodo, BorderLayout.SOUTH);
	}

	public void mostrarNombreJugador(String nombreJugador) {
		if (nombreJugador != null && !nombreJugador.trim().isEmpty()) {
			lblNombre.setText(nombreJugador);
		}
	}
	
	
	
	public void actualizarFicha(int edad, String equipo, double ovr) {
		lblDatosJugador.setText("Edad: " + edad + " | Nacionalidad: - | Posición: -");
		lblEquipo.setText("Equipo: " + equipo);
		lblOVR.setText(String.valueOf(Math.round(ovr)));
	}

	public void mostrarTemporada(Temporada temporada) {
		int partidos = temporada.getPartidosJugados();

		lblPuntos.setText(formatearMedia(temporada.getPuntosTotales(), partidos));
		lblRebotes.setText(formatearMedia(temporada.getRebotesTotales(), partidos));
		lblAsistencias.setText(formatearMedia(temporada.getAsistenciasTotales(), partidos));
		lblRobos.setText(formatearMedia(temporada.getRobosTotales(), partidos));
		lblTapones.setText(formatearMedia(temporada.getTaponesTotales(), partidos));
		lblMinutos.setText(formatearMedia(temporada.getMinutosTotales(), partidos));

		lblPeriodo.setText("Medias por partido - Temporada " + temporada.getNombreTemporada());
	}
	
	private JPanel crearFichaJugador() {

		// Ficha del jugador
		JPanel panelFicha = new JPanel(new BorderLayout(20, 0));
		panelFicha.setBackground(COLOR_TARJETA);
		panelFicha.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Datos
		JPanel panelDatos = new JPanel(new GridLayout(3, 1, 0, 8));
		panelDatos.setOpaque(false);

		lblNombre = new JLabel("Sin jugador");
		lblNombre.setFont(new Font("Arial", Font.BOLD, 24));
		lblNombre.setForeground(Color.WHITE);

		lblDatosJugador = new JLabel("Edad: - | Nacionalidad: - | Posición: -");
		lblDatosJugador.setFont(new Font("Arial", Font.PLAIN, 14));
		lblDatosJugador.setForeground(Color.LIGHT_GRAY);

		lblEquipo = new JLabel("Equipo: -");
		lblEquipo.setFont(new Font("Arial", Font.PLAIN, 14));
		lblEquipo.setForeground(Color.LIGHT_GRAY);

		panelDatos.add(lblNombre);
		panelDatos.add(lblDatosJugador);
		panelDatos.add(lblEquipo);

		panelFicha.add(panelDatos, BorderLayout.CENTER);

		// OVR
		JPanel panelOVR = new JPanel(new BorderLayout());
		panelOVR.setBackground(COLOR_FONDO);
		panelOVR.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		JLabel lblTituloOVR = new JLabel("OVR", SwingConstants.CENTER);
		lblTituloOVR.setFont(new Font("Arial", Font.BOLD, 14));
		lblTituloOVR.setForeground(Color.WHITE);

		lblOVR = new JLabel("-", SwingConstants.CENTER);
		lblOVR.setFont(new Font("Arial", Font.BOLD, 34));
		lblOVR.setForeground(COLOR_DORADO);

		panelOVR.add(lblTituloOVR, BorderLayout.NORTH);
		panelOVR.add(lblOVR, BorderLayout.CENTER);

		panelFicha.add(panelOVR, BorderLayout.EAST);

		return panelFicha;
	}
	
	private JPanel crearPanelEstadisticas() {
		JPanel panelEstadisticas = new JPanel(new GridLayout(2, 3, 12, 12));
		panelEstadisticas.setOpaque(false);

		panelEstadisticas.add(crearTarjetaEstadistica("PUNTOS", lblPuntos));
		panelEstadisticas.add(crearTarjetaEstadistica("REBOTES", lblRebotes));
		panelEstadisticas.add(crearTarjetaEstadistica("ASISTENCIAS", lblAsistencias));
		panelEstadisticas.add(crearTarjetaEstadistica("ROBOS", lblRobos));
		panelEstadisticas.add(crearTarjetaEstadistica("TAPONES", lblTapones));
		panelEstadisticas.add(crearTarjetaEstadistica("MINUTOS", lblMinutos));

		return panelEstadisticas;
	}

	private JPanel crearTarjetaEstadistica(String titulo, JLabel lblValor) {
		JPanel panelTarjeta = new JPanel(new BorderLayout(0, 8));
		panelTarjeta.setBackground(COLOR_TARJETA);
		panelTarjeta.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

		JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));
		lblTitulo.setForeground(Color.WHITE);

		lblValor.setHorizontalAlignment(SwingConstants.CENTER);
		lblValor.setFont(new Font("Arial", Font.BOLD, 32));
		lblValor.setForeground(COLOR_DORADO);

		panelTarjeta.add(lblTitulo, BorderLayout.NORTH);
		panelTarjeta.add(lblValor, BorderLayout.CENTER);

		return panelTarjeta;
	}
	
	private String formatearMedia(int total, int partidosJugados) {
		if (partidosJugados == 0) {
			return "-";
		}
		double media = (double) total / partidosJugados;
		double mediaRedondeada = Math.round(media * 10) / 10.0;
		return Double.toString(mediaRedondeada);
	}
}