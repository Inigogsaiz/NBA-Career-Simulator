package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

public final class JDialogProgreso extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	
	private JFrame ventanaCarrera;

	public JDialogProgreso(JFrame ventanaPadre) {
		
		// //IAG (herramienta: ChatGPT/Codex) Lo hemos usado para la elección del diálogo modal que impide usar la ventana de carrera hasta cerrar este diálogo.
		super(ventanaPadre, "Progreso de temporada", true);
		ventanaCarrera = ventanaPadre;

		setSize(560, 350);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal());
		setLocationRelativeTo(ventanaPadre);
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

		JLabel lblEstado = new JLabel("Actualizando atributos del jugador...");
		lblEstado.setFont(new Font("Arial", Font.PLAIN, 14));
		lblEstado.setForeground(Color.LIGHT_GRAY);
		lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

		JProgressBar barraProgreso = new JProgressBar(0, 100);
		barraProgreso.setValue(45);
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

		JLabel lblAviso = new JLabel("Vista previa visual - Sin simulación activa");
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

		JButton btnVerResultado = new JButton("VER RESULTADO");
		btnVerResultado.setFont(new Font("Arial", Font.BOLD, 14));
		btnVerResultado.setBackground(COLOR_DORADO);
		btnVerResultado.setForeground(COLOR_FONDO);
		btnVerResultado.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

		btnVerResultado.addActionListener(e -> {
			JDialogResultadoTemporada resultado = new JDialogResultadoTemporada(ventanaCarrera);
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
}