package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import domain.ResultadoPartido;
import domain.SimuladorCarrera;

public final class JDialogProgreso extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	
	private JFrame ventanaCarrera;
	private JLabel lblEstado;
	private JProgressBar barraProgreso;
	private JButton btnVerResultado;
	private transient Thread hiloTemporada;
	private int partidosJugados;
	private int puntosTotales;
	private int minutosTotales;
	private int rebotesTotales;
	private int asistenciasTotales;
	private int robosTotales;
	private int taponesTotales;

	public JDialogProgreso(JFrame ventanaPadre) {
		
		// //IAG (herramienta: ChatGPT/Codex) Lo hemos usado para la elección del diálogo modal que impide usar la ventana de carrera hasta cerrar este diálogo.
		super(ventanaPadre, "Progreso de temporada", true);
		ventanaCarrera = ventanaPadre;

		setSize(560, 350);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal());
		setLocationRelativeTo(ventanaPadre);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				iniciarTemporada();
			}

			@Override
			public void windowClosed(WindowEvent e) {
				if (hiloTemporada != null) hiloTemporada.interrupt();
			}
		});
	}

	private JPanel crearPanelPrincipal() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(0, 25));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		// Cabecera
		JPanel panelCabecera = new JPanel();
		panelCabecera.setLayout(new BoxLayout(panelCabecera, BoxLayout.Y_AXIS));
		panelCabecera.setOpaque(false);

		JLabel lblTitulo = new JLabel("SIMULACIÓN DE TEMPORADA");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		lblTitulo.setForeground(Color.WHITE);

		JLabel lblTemporada = new JLabel("Temporada 2030/31");
		lblTemporada.setFont(new Font("Arial", Font.PLAIN, 16));
		lblTemporada.setForeground(COLOR_DORADO);

		panelCabecera.add(lblTitulo);
		panelCabecera.add(Box.createVerticalStrut(8));
		panelCabecera.add(lblTemporada);

		panelPrincipal.add(panelCabecera, BorderLayout.NORTH);

		// Progreso
		JPanel panelProgreso = new JPanel();
		panelProgreso.setLayout(new BoxLayout(panelProgreso, BoxLayout.Y_AXIS));
		panelProgreso.setOpaque(false);

		lblEstado = new JLabel("Preparando la temporada de ejemplo...");
		lblEstado.setFont(new Font("Arial", Font.PLAIN, 14));
		lblEstado.setForeground(Color.LIGHT_GRAY);
		lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

		barraProgreso = new JProgressBar(0, 100);
		barraProgreso.setValue(0);
		barraProgreso.setStringPainted(true);
		barraProgreso.setFont(new Font("Arial", Font.BOLD, 14));
		barraProgreso.setForeground(COLOR_DORADO);
		barraProgreso.setBackground(new Color(26, 42, 65));
		barraProgreso.setBorderPainted(false);
		barraProgreso.setPreferredSize(new Dimension(450, 26));
		barraProgreso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		barraProgreso.setAlignmentX(Component.LEFT_ALIGNMENT);

		panelProgreso.add(lblEstado);
		panelProgreso.add(Box.createVerticalStrut(12));
		panelProgreso.add(barraProgreso);

		panelPrincipal.add(panelProgreso, BorderLayout.CENTER);

		// Parte inferior
		JPanel panelInferior = new JPanel(new BorderLayout(0, 12));
		panelInferior.setOpaque(false);

		JLabel lblAviso = new JLabel("Simulación de prueba con un jugador de 76 de OVR");
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 12));
		lblAviso.setForeground(Color.LIGHT_GRAY);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		panelBotones.setOpaque(false);

		JButton btnVolver = new JButton("VOLVER");
		btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
		btnVolver.setBackground(COLOR_DORADO);
		btnVolver.setForeground(COLOR_FONDO);
		btnVolver.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

		btnVolver.addActionListener(e -> {
			dispose();
		});

		btnVerResultado = new JButton("VER RESULTADO");
		btnVerResultado.setEnabled(false);
		btnVerResultado.setFont(new Font("Arial", Font.BOLD, 14));
		btnVerResultado.setBackground(COLOR_DORADO);
		btnVerResultado.setForeground(COLOR_FONDO);
		btnVerResultado.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

		btnVerResultado.addActionListener(e -> {
			JDialogResultadoTemporada resultado = new JDialogResultadoTemporada(ventanaCarrera, partidosJugados, puntosTotales, minutosTotales, rebotesTotales, asistenciasTotales, robosTotales, taponesTotales);
			dispose();
			resultado.setVisible(true);
		});
		
		panelBotones.add(btnVolver);
		panelBotones.add(btnVerResultado);

		panelInferior.add(lblAviso, BorderLayout.NORTH);
		panelInferior.add(panelBotones, BorderLayout.SOUTH);

		panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

		return panelPrincipal;
	}
	
	private void iniciarTemporada() {
		final int totalPartidos = 82;
		final double ovrPrueba = 76;
		final String posicionPrueba = "Base";
		final int rebotePrueba = 55;
		final int pasePrueba = 82;
		final int defensaPrueba = 75;

		hiloTemporada = new Thread(() -> {
			SimuladorCarrera simulador = new SimuladorCarrera();
			int partidosDeBajaPendientes = 0;
			
			try {
				for (int i = 1; i <= totalPartidos; i++) {
					Thread.sleep(40);
					
					ResultadoPartido partido = simulador.simularPartido(ovrPrueba, partidosDeBajaPendientes, posicionPrueba, rebotePrueba, pasePrueba, defensaPrueba);
					partidosDeBajaPendientes = partido.getPartidosDeBajaPendientes();
					
					int numeroPartido  = i;
					String resumen = "Partido " + numeroPartido + ": " + partido.getMinutos()+ " min y " + partido.getPuntos() + " puntos";

					SwingUtilities.invokeLater(() -> {
						if (!isDisplayable()) return;

						if (partido.getMinutos() > 0) {
							partidosJugados++;
							puntosTotales += partido.getPuntos();
							minutosTotales += partido.getMinutos();
							rebotesTotales += partido.getRebotes();
							asistenciasTotales += partido.getAsistencias();
							robosTotales += partido.getRobos();
							taponesTotales += partido.getTapones();
						}
						
						barraProgreso.setValue(numeroPartido  * 100 / totalPartidos);
						lblEstado.setText(resumen);

						if (numeroPartido  == totalPartidos) {
							btnVerResultado.setEnabled(true);
						}
					});
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}, "Progreso-temporada");

		hiloTemporada.start();
	}
}