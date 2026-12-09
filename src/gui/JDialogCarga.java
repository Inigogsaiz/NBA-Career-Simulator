package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class JDialogCarga extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	
	private JPanelFondo panelPrincipal;
	private JLabel lblLogo;
	private JLabel lblEstado;
	private JProgressBar barraCarga;
	private JButton btnContinuar;

	private transient Thread hiloCarga;
	private volatile boolean cancelada;
	private boolean cargaAceptada;

	public JDialogCarga(JFrame ventanaPadre) {
		super(ventanaPadre, "NBA Career Simulator - Carga", true);

		setSize(600, 460);
		setResizable(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setContentPane(crearPanelPrincipal());
		setLocationRelativeTo(ventanaPadre);
		
		//IAG (herramienta: ChatGPT)
		// Hemos pedido ayuda para preparar la pantalla de carga y gestionar su apertura y cierre con el WindowAdapter.
		addWindowListener(new WindowAdapter() {
			
			@Override
			public void windowOpened(WindowEvent e) {
				iniciarCarga();
			}
			
			@Override
			public void windowClosed(WindowEvent e) {
				cancelada = true;
				if (hiloCarga != null) hiloCarga.interrupt();
			}

		});
			
		

	}

	private JPanel crearPanelPrincipal() {
		panelPrincipal = new JPanelFondo();
		panelPrincipal.setLayout(new BorderLayout(0, 20));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		lblLogo = crearLogo();
		panelPrincipal.add(lblLogo, BorderLayout.NORTH);

		// Contenido
		JPanel panelContenido = new JPanel();
		panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
		panelContenido.setOpaque(false);

		JLabel lblTitulo = new JLabel("PREPARANDO TU CARRERA");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		lblTitulo.setForeground(Color.WHITE);
		lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

		lblEstado = new JLabel("Cargando recursos del juego...");
		lblEstado.setFont(new Font("Arial", Font.PLAIN, 14));
		lblEstado.setForeground(Color.LIGHT_GRAY);
		lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Barra de carga
		barraCarga = new JProgressBar(0, 100);
		barraCarga.setStringPainted(true);
		barraCarga.setForeground(COLOR_DORADO);
		barraCarga.setBackground(COLOR_FONDO);
		barraCarga.setBorderPainted(false);
		barraCarga.setPreferredSize(new Dimension(450, 24));
		barraCarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		barraCarga.setAlignmentX(Component.CENTER_ALIGNMENT);

		panelContenido.add(lblTitulo);
		panelContenido.add(Box.createVerticalStrut(8));
		panelContenido.add(lblEstado);
		panelContenido.add(Box.createVerticalStrut(18));
		panelContenido.add(barraCarga);
		
		panelPrincipal.add(panelContenido, BorderLayout.CENTER);
		
		// Botón
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		panelBotones.setOpaque(false);

		JButton btnCancelar = new JButton("CANCELAR");
		btnCancelar.addActionListener(e -> dispose());

		btnContinuar = new JButton("CONTINUAR");
		for (JButton boton : new JButton[] { btnCancelar, btnContinuar }) {
			boton.setFont(new Font("Arial", Font.BOLD, 14));
			boton.setBackground(COLOR_DORADO);
			boton.setForeground(COLOR_FONDO);
			boton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
			boton.setFocusPainted(false);
			boton.setPreferredSize(new Dimension(165, 38));
		}
		btnContinuar.setEnabled(false);

		btnContinuar.addActionListener(e -> {
			cargaAceptada = true;
			dispose();
		});

		panelBotones.add(btnCancelar);
		panelBotones.add(btnContinuar);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		return panelPrincipal;
	}

	private JLabel crearLogo() {
		JLabel lblLogo = new JLabel("NBA CAREER SIMULATOR", SwingConstants.CENTER);
		lblLogo.setFont(new Font("Arial", Font.BOLD, 22));
		lblLogo.setForeground(COLOR_DORADO);


		return lblLogo;
	}
	
//	private void iniciarCarga() {
//		if (hiloCarga != null) {
//			return;
//		}
//
//		hiloCarga = new Thread(() -> {
//			try {
//				if (cancelada) {
//					return;
//				}
//
//				BufferedImage fondo = cargarImagen("resources/images/fondo-menu.png");
//
//				if (cancelada) {
//					return;
//				}
//
//				SwingUtilities.invokeLater(() -> {
//					if (cancelada || !isDisplayable()) {
//						return;
//					}
//
//					panelPrincipal.setImagenFondo(fondo);
//					barraCarga.setValue(50);
//					lblEstado.setText("Fondo preparado. Cargando el logo...");
//				});
//
//				BufferedImage logo = cargarImagen("resources/images/logo.png");
//
//				if (cancelada) {
//					return;
//				}
//
//				ImageIcon iconoLogo = new ImageIcon(logo.getScaledInstance(100, -1, Image.SCALE_SMOOTH));
//
//				SwingUtilities.invokeLater(() -> {
//					if (cancelada || !isDisplayable()) {
//						return;
//					}
//
//					lblLogo.setIcon(iconoLogo);
//					lblLogo.setText("");
//					barraCarga.setValue(100);
//					lblEstado.setText("Recursos preparados. Puedes continuar.");
//					btnContinuar.setEnabled(true);
//				});
//
//			} catch (IOException e) {
//				SwingUtilities.invokeLater(() -> {
//					if (cancelada || !isDisplayable()) {
//						return;
//					}
//
//					lblEstado.setText("No se ha podido completar la carga.");
//					JOptionPane.showMessageDialog(this, e.getMessage(), "Error de carga", JOptionPane.ERROR_MESSAGE);
//				});
//			}
//		}, "Carga-recursos");
//
//		hiloCarga.start();
//	}
	
	private void iniciarCarga() {
		if (hiloCarga != null) return;

		hiloCarga = new Thread(() -> {
			try {
				BufferedImage fondo = cargarImagen("resources/images/fondo-menu.png");
				BufferedImage logo = cargarImagen("resources/images/logo.png");
				ImageIcon iconoLogo = new ImageIcon(logo.getScaledInstance(100, -1, Image.SCALE_SMOOTH));

				if (cancelada) return;

				SwingUtilities.invokeLater(() -> {
					if (cancelada || !isDisplayable()) return;

					panelPrincipal.setImagenFondo(fondo);
					lblLogo.setIcon(iconoLogo);
					lblLogo.setText("");
					lblEstado.setText("Preparando tu carrera...");
				});

				// Espera simulada de 3 segundos
				for (int i = 1; i <= 100; i++) {
					Thread.sleep(30);
					int porcentaje = i;

					SwingUtilities.invokeLater(() -> {
						if (cancelada || !isDisplayable()) return;

						barraCarga.setValue(porcentaje);

						if (porcentaje == 100) {
							lblEstado.setText("Todo listo. Puedes continuar.");
							btnContinuar.setEnabled(true);
						}
					});
				}

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} catch (IOException e) {
				SwingUtilities.invokeLater(() -> {
					if (cancelada || !isDisplayable()) return;

					lblEstado.setText("No se ha podido completar la carga.");
					JOptionPane.showMessageDialog(this, e.getMessage(), "Error de carga", JOptionPane.ERROR_MESSAGE);
				});
			}
		}, "Carga-recursos");

		hiloCarga.start();
	}

	private BufferedImage cargarImagen(String ruta) throws IOException {
		File archivo = new File(ruta);

		if (!archivo.isFile()) {
			throw new IOException("No se encuentra la imagen: " + ruta);
		}

		BufferedImage imagen = ImageIO.read(archivo);

		if (imagen == null) {
			throw new IOException("El archivo no contiene una imagen válida: " + ruta);
		}

		return imagen;
	}

	public boolean isCargaAceptada() {
		return cargaAceptada;
	}
}