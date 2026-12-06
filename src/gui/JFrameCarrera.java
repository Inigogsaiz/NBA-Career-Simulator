package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.CardLayout;

public final class JFrameCarrera extends JFrame {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	private CardLayout tarjetas;
	private JPanel panelCentral;
	private JPanelResumenCarrera panelResumen;

	public JFrameCarrera() {
		setTitle("NBA Career Simulator - Carrera");
		// Icono de la ventana
		ImageIcon iconoVentana = new ImageIcon("resources/images/logo.png");

		if (iconoVentana.getIconWidth() > 0) {
			setIconImage(iconoVentana.getImage());
		}
		setSize(1000, 650);
		setMinimumSize(new Dimension(850, 550));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setContentPane(crearPanelPrincipal());
	}
	
	public JFrameCarrera(String nombreJugador) {
		this();
		panelResumen.mostrarNombreJugador(nombreJugador);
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

		panelResumen = new JPanelResumenCarrera();
		panelCentral.add(panelResumen, "resumen");
		panelCentral.add(new JPanelAtributos(), "atributos");
		panelCentral.add(new JPanelHistorial(), "historial");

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
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonUniverso());
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonConfiguracion());
		panelNavegacion.add(Box.createVerticalGlue());
		panelNavegacion.add(crearBotonAvanzar());
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonMenu());
		
		panelPrincipal.add(panelNavegacion, BorderLayout.WEST);

		return panelPrincipal;
	}

	private JButton crearBotonNavegacion(String texto, String seccion) {
		JButton btn = new JButton(texto);

		btn.setFont(new Font("Arial", Font.BOLD, 16));
		btn.setBackground(COLOR_DORADO);
		btn.setForeground(COLOR_FONDO);
		btn.setPreferredSize(new Dimension(170, 45));
		btn.setMaximumSize(new Dimension(170, 45));
		btn.setAlignmentX(Component.LEFT_ALIGNMENT);
		btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		btn.addActionListener(e -> {
			tarjetas.show(panelCentral, seccion);
		});

		return btn;
	}
	
	private JButton crearBotonAvanzar() {
		JButton btnAvanzar = new JButton("AVANZAR CARRERA");

		btnAvanzar.setFont(new Font("Arial", Font.BOLD, 14));
		btnAvanzar.setBackground(COLOR_DORADO);
		btnAvanzar.setForeground(COLOR_FONDO);
		btnAvanzar.setPreferredSize(new Dimension(170, 45));
		btnAvanzar.setMaximumSize(new Dimension(170, 45));
		btnAvanzar.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnAvanzar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		btnAvanzar.addActionListener(e -> {
			JDialogProgreso dialogo = new JDialogProgreso(this);
			dialogo.setVisible(true);
		});

		return btnAvanzar;
	}
	
	private JButton crearBotonConfiguracion() {
		JButton btnConfiguracion = new JButton("CONFIGURACIÓN");

		btnConfiguracion.setFont(new Font("Arial", Font.BOLD, 14));
		btnConfiguracion.setBackground(COLOR_DORADO);
		btnConfiguracion.setForeground(COLOR_FONDO);
		btnConfiguracion.setPreferredSize(new Dimension(170, 45));
		btnConfiguracion.setMaximumSize(new Dimension(170, 45));
		btnConfiguracion.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnConfiguracion.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		btnConfiguracion.addActionListener(e -> {
			JDialogConfiguracion dialogo = new JDialogConfiguracion(this);
			dialogo.setVisible(true);
		});

		return btnConfiguracion;
	}
	
	private JButton crearBotonAccion(String texto) {
		JButton btn = new JButton(texto);

		btn.setFont(new Font("Arial", Font.BOLD, 14));
		btn.setBackground(COLOR_DORADO);
		btn.setForeground(COLOR_FONDO);
		btn.setPreferredSize(new Dimension(170, 45));
		btn.setMaximumSize(new Dimension(170, 45));
		btn.setAlignmentX(Component.LEFT_ALIGNMENT);
		btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		return btn;
	}

	private JButton crearBotonUniverso() {
		JButton btnUniverso = crearBotonAccion("UNIVERSO NBA");

		btnUniverso.addActionListener(e -> {
			Navegacion.abrirUniversoNBA();
		});

		return btnUniverso;
	}

	private JButton crearBotonMenu() {
		JButton btnMenu = crearBotonAccion("VOLVER AL MENÚ");

		btnMenu.addActionListener(e -> {
			Navegacion.mostrarMenuPrincipal();
			dispose();
		});

		return btnMenu;
	}
}