package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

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

	public JPanelResumenCarrera() {
		setLayout(new BorderLayout(0, 20));
		setBackground(COLOR_FONDO);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		add(crearFichaJugador(), BorderLayout.NORTH);

		JLabel lblMensaje = new JLabel("Todavía no hay una partida cargada.", SwingConstants.CENTER);
		lblMensaje.setFont(new Font("Arial", Font.PLAIN, 16));
		lblMensaje.setForeground(Color.LIGHT_GRAY);

		add(lblMensaje, BorderLayout.CENTER);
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
}