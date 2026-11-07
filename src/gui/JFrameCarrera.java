package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import java.awt.CardLayout;

public final class JFrameCarrera extends JFrame {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_PANEL = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	private CardLayout tarjetas;
	private JPanel panelCentral;

	public JFrameCarrera() {
		setTitle("NBA Career Simulator - Carrera");
		setSize(1000, 650);
		setMinimumSize(new Dimension(850, 550));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setContentPane(crearPanelPrincipal());
	}

	private JPanel crearPanelPrincipal() {

		// Panel principal
		JPanel panelPrincipal = new JPanel(new BorderLayout(20, 20));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		JLabel lblTitulo = new JLabel("MI CARRERA");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 28));
		lblTitulo.setForeground(COLOR_DORADO);

		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

		// Secciones
		tarjetas = new CardLayout();
		panelCentral = new JPanel(tarjetas);

		panelCentral.add(crearPanelSeccion("Resumen de carrera"), "resumen");
		panelCentral.add(crearPanelSeccion("Atributos del jugador"), "atributos");
		panelCentral.add(crearPanelSeccion("Historial de temporadas"), "historial");

		panelPrincipal.add(panelCentral, BorderLayout.CENTER);

		// Navegación
		JPanel panelNavegacion = new JPanel();
		panelNavegacion.setLayout(new BoxLayout(panelNavegacion, BoxLayout.Y_AXIS));
		panelNavegacion.setOpaque(false);

		panelNavegacion.add(crearBotonNavegacion("RESUMEN", "resumen"));
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonNavegacion("ATRIBUTOS", "atributos"));
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonNavegacion("HISTORIAL", "historial"));

		panelPrincipal.add(panelNavegacion, BorderLayout.WEST);

		return panelPrincipal;
	}

	private JPanel crearPanelSeccion(String titulo) {
		JPanel panel = new JPanel(new BorderLayout(0, 20));
		panel.setBackground(COLOR_PANEL);
		panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		lblTitulo.setForeground(Color.WHITE);

		JLabel lblMensaje = new JLabel("Todavía no hay una partida cargada.", SwingConstants.CENTER);
		lblMensaje.setFont(new Font("Arial", Font.PLAIN, 16));
		lblMensaje.setForeground(Color.LIGHT_GRAY);

		panel.add(lblTitulo, BorderLayout.NORTH);
		panel.add(lblMensaje, BorderLayout.CENTER);

		return panel;
	}

	private JButton crearBotonNavegacion(String texto, String seccion) {
		JButton btn = new JButton(texto);

		btn.setFont(new Font("Arial", Font.BOLD, 16));
		btn.setBackground(COLOR_DORADO);
		btn.setForeground(COLOR_FONDO);
		btn.setPreferredSize(new Dimension(170, 45));
		btn.setMaximumSize(new Dimension(170, 45));
		btn.setAlignmentX(Component.LEFT_ALIGNMENT);

		btn.addActionListener(e -> {
			tarjetas.show(panelCentral, seccion);
		});

		return btn;
	}
}