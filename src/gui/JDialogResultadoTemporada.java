package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public final class JDialogResultadoTemporada extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	public JDialogResultadoTemporada(JFrame ventanaPadre, int partidosJugados, int puntosTotales, int minutosTotales, int rebotesTotales, int asistenciasTotales, int robosTotales, int taponesTotales)  {
		super(ventanaPadre, "Resultado de temporada", true);

		setSize(700, 560);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal(partidosJugados, puntosTotales, minutosTotales, rebotesTotales, asistenciasTotales, robosTotales, taponesTotales));
		setLocationRelativeTo(ventanaPadre);
	}

	private JPanel crearPanelPrincipal(int partidosJugados, int puntosTotales, int minutosTotales, int rebotesTotales, int asistenciasTotales, int robosTotales, int taponesTotales)  {
		JPanel panelPrincipal = new JPanel(new BorderLayout(0, 20));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		// Cabecera
		JPanel panelCabecera = new JPanel(new GridLayout(2, 1, 0, 8));
		panelCabecera.setOpaque(false);

		JLabel lblTitulo = new JLabel("RESULTADO DE TEMPORADA", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitulo.setForeground(Color.WHITE);

		JLabel lblTemporada = new JLabel("2030/31 - Celtics - " + partidosJugados + " partidos jugados", SwingConstants.CENTER);
		lblTemporada.setFont(new Font("Arial", Font.PLAIN, 16));
		lblTemporada.setForeground(COLOR_DORADO);

		panelCabecera.add(lblTitulo);
		panelCabecera.add(lblTemporada);

		panelPrincipal.add(panelCabecera, BorderLayout.NORTH);

		// Contenido
		JPanel panelContenido = new JPanel(new BorderLayout(0, 15));
		panelContenido.setOpaque(false);

		JLabel lblOVR = new JLabel("OVR 78 → 81  (+3)", SwingConstants.CENTER);
		lblOVR.setFont(new Font("Arial", Font.BOLD, 30));
		lblOVR.setForeground(COLOR_DORADO);
		lblOVR.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

		panelContenido.add(lblOVR, BorderLayout.NORTH);

		// Estadísticas
		JPanel panelEstadisticas = new JPanel(new GridLayout(2, 3, 12, 12));
		panelEstadisticas.setOpaque(false);

		panelEstadisticas.add(crearTarjeta("PUNTOS", formatearMedia(puntosTotales, partidosJugados)));
		panelEstadisticas.add(crearTarjeta("REBOTES", formatearMedia(rebotesTotales, partidosJugados)));
		panelEstadisticas.add(crearTarjeta("ASISTENCIAS", formatearMedia(asistenciasTotales, partidosJugados)));
		panelEstadisticas.add(crearTarjeta("ROBOS", formatearMedia(robosTotales, partidosJugados)));
		panelEstadisticas.add(crearTarjeta("TAPONES", formatearMedia(taponesTotales, partidosJugados)));	
		panelEstadisticas.add(crearTarjeta("MINUTOS", formatearMedia(minutosTotales, partidosJugados)));

		panelContenido.add(panelEstadisticas, BorderLayout.CENTER);

		// Balance
		JPanel panelBalance = new JPanel(new GridLayout(3, 1, 0, 6));
		panelBalance.setOpaque(false);

		String[] textos = {
			"Balance del equipo: 47 victorias y 35 derrotas.",
			"Premios individuales: ninguno.",
			"Evolución destacada: mejora en pase y tiro."
		};

		for (String texto : textos) {
			JLabel lblDato = new JLabel(texto);
			lblDato.setFont(new Font("Arial", Font.PLAIN, 14));
			lblDato.setForeground(Color.LIGHT_GRAY);
			panelBalance.add(lblDato);
		}

		panelContenido.add(panelBalance, BorderLayout.SOUTH);

		panelPrincipal.add(panelContenido, BorderLayout.CENTER);

		// Parte inferior
		JPanel panelInferior = new JPanel(new BorderLayout(0, 10));
		panelInferior.setOpaque(false);

		JLabel lblAviso = new JLabel("Medias por partido simulado. OVR, equipo y premios de ejemplo.");
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 12));
		lblAviso.setForeground(Color.LIGHT_GRAY);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		panelBotones.setOpaque(false);

		JButton btnContinuar = new JButton("CONTINUAR");
		btnContinuar.setFont(new Font("Arial", Font.BOLD, 14));
		btnContinuar.setBackground(COLOR_DORADO);
		btnContinuar.setForeground(COLOR_FONDO);
		btnContinuar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		btnContinuar.addActionListener(e -> {
			dispose();
		});

		panelBotones.add(btnContinuar);

		panelInferior.add(lblAviso, BorderLayout.NORTH);
		panelInferior.add(panelBotones, BorderLayout.SOUTH);

		panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

		return panelPrincipal;
	}

	private String formatearMedia(int total, int partidosJugados) {
		if (partidosJugados == 0) {
			return "-";
		}
		double media = (double) total / partidosJugados;
		double mediaRedondeada = Math.round(media * 10) / 10.0;
		return Double.toString(mediaRedondeada);
	}
	
	private JPanel crearTarjeta(String titulo, String valor) {
		JPanel panelTarjeta = new JPanel(new BorderLayout(0, 8));
		panelTarjeta.setBackground(COLOR_TARJETA);
		panelTarjeta.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 13));
		lblTitulo.setForeground(Color.WHITE);

		JLabel lblValor = new JLabel(valor, SwingConstants.CENTER);
		lblValor.setFont(new Font("Arial", Font.BOLD, 26));
		lblValor.setForeground(COLOR_DORADO);

		panelTarjeta.add(lblTitulo, BorderLayout.NORTH);
		panelTarjeta.add(lblValor, BorderLayout.CENTER);

		return panelTarjeta;
	}
}