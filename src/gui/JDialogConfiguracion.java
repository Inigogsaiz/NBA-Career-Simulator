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
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

public final class JDialogConfiguracion extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	public JDialogConfiguracion(JFrame ventanaPadre) {
		super(ventanaPadre, "Configuración", true);

		setSize(540, 430);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal());
		setLocationRelativeTo(ventanaPadre);
	}
	
	//IAG (herramienta: ChatGPT)
	// Ayuda para configurar JCheckBox y diseñar los controles de música y volumen.
	// Por ahora solo son controles visuales, la reproducción de audio la pondremos más adelante.

	private JPanel crearPanelPrincipal() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(0, 20));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		JLabel lblTitulo = new JLabel("CONFIGURACIÓN");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitulo.setForeground(COLOR_DORADO);

		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

		// Controles
		JPanel panelContenido = new JPanel();
		panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
		panelContenido.setOpaque(false);

		JCheckBox chkMusica = new JCheckBox("Música de fondo", true);
		chkMusica.setFont(new Font("Arial", Font.PLAIN, 16));
		chkMusica.setForeground(Color.WHITE);
		chkMusica.setOpaque(false);
		chkMusica.setAlignmentX(Component.LEFT_ALIGNMENT);

		// Volumen
		JPanel panelVolumen = new JPanel(new BorderLayout(0, 8));
		panelVolumen.setOpaque(false);
		panelVolumen.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelVolumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));

		JLabel lblVolumen = new JLabel("Volumen: 40 %");
		lblVolumen.setFont(new Font("Arial", Font.PLAIN, 16));
		lblVolumen.setForeground(Color.WHITE);

		JSlider sliderVolumen = new JSlider(0, 100, 40);
		sliderVolumen.setOpaque(false);

		sliderVolumen.addChangeListener(e -> {
			lblVolumen.setText("Volumen: " + sliderVolumen.getValue() + " %");
		});

		chkMusica.addActionListener(e -> {
			sliderVolumen.setEnabled(chkMusica.isSelected());
		});

		panelVolumen.add(lblVolumen, BorderLayout.NORTH);
		panelVolumen.add(sliderVolumen, BorderLayout.CENTER);

		// Animaciones
		JCheckBox chkAnimaciones = new JCheckBox("Animaciones de la interfaz", true);
		chkAnimaciones.setFont(new Font("Arial", Font.PLAIN, 16));
		chkAnimaciones.setForeground(Color.WHITE);
		chkAnimaciones.setOpaque(false);
		chkAnimaciones.setAlignmentX(Component.LEFT_ALIGNMENT);

		panelContenido.add(chkMusica);
		panelContenido.add(Box.createVerticalStrut(20));
		panelContenido.add(panelVolumen);
		panelContenido.add(Box.createVerticalStrut(20));
		panelContenido.add(chkAnimaciones);

		panelPrincipal.add(panelContenido, BorderLayout.CENTER);

		// Parte inferior
		JPanel panelInferior = new JPanel(new BorderLayout(0, 12));
		panelInferior.setOpaque(false);

		JLabel lblAviso = new JLabel("Vista previa visual - Sin guardar ni aplicar cambios");
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 12));
		lblAviso.setForeground(Color.LIGHT_GRAY);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		panelBotones.setOpaque(false);

		JButton btnVolver = new JButton("VOLVER");
		btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
		btnVolver.setBackground(COLOR_DORADO);
		btnVolver.setForeground(COLOR_FONDO);
		btnVolver.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

		btnVolver.addActionListener(e -> {
			dispose();
		});

		panelBotones.add(btnVolver);

		panelInferior.add(lblAviso, BorderLayout.NORTH);
		panelInferior.add(panelBotones, BorderLayout.SOUTH);

		panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

		return panelPrincipal;
	}
}