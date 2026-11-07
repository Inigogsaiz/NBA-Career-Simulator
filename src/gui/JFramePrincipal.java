package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public final class JFramePrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	public JFramePrincipal() {

		// Ventana
		setTitle("NBA Career Simulator");
		setSize(1000, 650);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setResizable(false);

		setContentPane(crearPanelPrincipal());

		// Cerrar ventana
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				confirmarSalida();
			}
		});
	}

	private JPanel crearPanelPrincipal() {

		// Panel principal
		JPanel panelPrincipal = new JPanel(new BorderLayout(0, 30));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

		// Título
		JLabel lblTitulo = new JLabel("NBA CAREER SIMULATOR", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
		lblTitulo.setForeground(COLOR_DORADO);

		// Descripción
		JLabel lblDescripcion = new JLabel("CREA TU HISTORIA EN LA NBA", SwingConstants.CENTER);
		lblDescripcion.setFont(new Font("Arial", Font.BOLD, 22));
		lblDescripcion.setForeground(Color.WHITE);

		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);
		panelPrincipal.add(lblDescripcion, BorderLayout.CENTER);

		return panelPrincipal;
	}

	private void confirmarSalida() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres salir del juego?", "Salir", JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {
			dispose();
		}
	}
}