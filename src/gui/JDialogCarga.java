package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public final class JDialogCarga extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	public JDialogCarga(JFrame ventanaPadre) {
		super(ventanaPadre, "NBA Career Simulator - Carga", true);

		setSize(600, 460);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal());
		setLocationRelativeTo(ventanaPadre);
	}

	private JPanel crearPanelPrincipal() {
		JPanel panelPrincipal = new JPanelFondo("resources/images/fondo-menu.png");
		panelPrincipal.setLayout(new BorderLayout(0, 20));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		panelPrincipal.add(crearLogo(), BorderLayout.NORTH);

		// Contenido
		JPanel panelContenido = new JPanel();
		panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
		panelContenido.setOpaque(false);

		JLabel lblTitulo = new JLabel("PREPARANDO TU CARRERA");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		lblTitulo.setForeground(Color.WHITE);
		lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel lblEstado = new JLabel("Cargando recursos del juego...");
		lblEstado.setFont(new Font("Arial", Font.PLAIN, 14));
		lblEstado.setForeground(Color.LIGHT_GRAY);
		lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Barra de carga
		JProgressBar barraCarga = new JProgressBar();
		barraCarga.setIndeterminate(true);
		barraCarga.setForeground(COLOR_DORADO);
		barraCarga.setBackground(COLOR_FONDO);
		barraCarga.setBorderPainted(false);
		barraCarga.setPreferredSize(new Dimension(450, 24));
		barraCarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		barraCarga.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel lblAviso = new JLabel("Vista previa visual - Sin carga real");
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 12));
		lblAviso.setForeground(Color.LIGHT_GRAY);
		lblAviso.setAlignmentX(Component.CENTER_ALIGNMENT);

		panelContenido.add(lblTitulo);
		panelContenido.add(Box.createVerticalStrut(8));
		panelContenido.add(lblEstado);
		panelContenido.add(Box.createVerticalStrut(18));
		panelContenido.add(barraCarga);
		panelContenido.add(Box.createVerticalStrut(12));
		panelContenido.add(lblAviso);

		panelPrincipal.add(panelContenido, BorderLayout.CENTER);

		// Botón
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		panelBotones.setOpaque(false);

		JButton btnCerrar = new JButton("CERRAR VISTA PREVIA");
		btnCerrar.setFont(new Font("Arial", Font.BOLD, 14));
		btnCerrar.setBackground(COLOR_DORADO);
		btnCerrar.setForeground(COLOR_FONDO);
		btnCerrar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

		btnCerrar.addActionListener(e -> {
			dispose();
		});

		panelBotones.add(btnCerrar);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		return panelPrincipal;
	}

	private JLabel crearLogo() {
		JLabel lblLogo = new JLabel("NBA CAREER SIMULATOR", SwingConstants.CENTER);
		lblLogo.setFont(new Font("Arial", Font.BOLD, 22));
		lblLogo.setForeground(COLOR_DORADO);

		ImageIcon iconoOriginal = new ImageIcon("resources/images/logo.png");

		if (iconoOriginal.getIconWidth() > 0) {
			Image imagenLogo = iconoOriginal.getImage().getScaledInstance(100, -1, Image.SCALE_SMOOTH);
			lblLogo.setIcon(new ImageIcon(imagenLogo));
			lblLogo.setText("");
		}

		return lblLogo;
	}
}