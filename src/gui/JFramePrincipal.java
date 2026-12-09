package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.GestorDB;
import domain.Partida;
import domain.Temporada;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Image;
import javax.swing.ImageIcon;

public final class JFramePrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private static final Color COLOR_HOVER = new Color(245, 195, 100); //IAG (herramienta: ChatGPT/Codex) Para la combinación de color mas clara

	private JButton btnContinuar;
	private boolean cargandoPartida;
	
	public JFramePrincipal() {

		// Ventana
		setTitle("NBA Career Simulator");
		// Icono de la ventana
		ImageIcon iconoVentana = new ImageIcon("resources/images/logo.png");

		if (iconoVentana.getIconWidth() > 0) {
			setIconImage(iconoVentana.getImage());
		}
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
			@Override
			public void windowActivated(WindowEvent e) {
				if (!cargandoPartida) actualizarBotonContinuar();
			}
		});
	}

	private JPanel crearPanelPrincipal() {

		// Panel principal
		JPanel panelPrincipal = new JPanelFondo("resources/images/fondo-menu.png");
		panelPrincipal.setLayout(new BorderLayout(0, 30));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

		// Título
		JLabel lblTitulo = new JLabel("NBA CAREER SIMULATOR", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
		lblTitulo.setForeground(COLOR_DORADO);

		// Logo
		ImageIcon logo = cargarLogo();

		if (logo != null) {
			lblTitulo.setIcon(logo);
			lblTitulo.setText("");
		}

		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

		// Panel central
		JPanel panelCentral = new JPanel(new GridBagLayout());
		panelCentral.setOpaque(false);

		JPanel panelContenido = new JPanel();
		panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
		panelContenido.setOpaque(false);

		JLabel lblDescripcion = new JLabel("CREA TU HISTORIA EN LA NBA");
		lblDescripcion.setFont(new Font("Arial", Font.BOLD, 22));
		lblDescripcion.setForeground(Color.WHITE);
		lblDescripcion.setAlignmentX(Component.CENTER_ALIGNMENT);

		panelContenido.add(lblDescripcion);
		panelContenido.add(Box.createVerticalStrut(35));

		// Botones
		JButton btnNuevaPartida = crearBoton("NUEVA PARTIDA");
		btnContinuar = crearBoton("CONTINUAR");
		btnContinuar.setEnabled(false);
		JButton btnUniversoNBA = crearBoton("UNIVERSO NBA");
		JButton btnSalir = crearBoton("SALIR");

		btnContinuar.setToolTipText("Todavía no hay una partida guardada.");
		btnContinuar.addActionListener(e -> continuarPartida());

		panelContenido.add(btnNuevaPartida);
		panelContenido.add(Box.createVerticalStrut(15));
		panelContenido.add(btnContinuar);
		panelContenido.add(Box.createVerticalStrut(15));
		panelContenido.add(btnUniversoNBA);
		panelContenido.add(Box.createVerticalStrut(15));
		panelContenido.add(btnSalir);

		//IAG (herramienta: ChatGPT)
		// Utilizamos IA porque no conseguíamos centrar el lema y ponerlo completo.
		// Recomendándonos usar GridBagConstraints para ajustarlo al espacio que habia disponible.
		GridBagConstraints ajustes = new GridBagConstraints();
		ajustes.fill = GridBagConstraints.HORIZONTAL;
		ajustes.weightx = 1.0;

		panelCentral.add(panelContenido, ajustes);
		panelPrincipal.add(panelCentral, BorderLayout.CENTER);

		// Parte inferior
		JPanel panelInferior = new JPanel(new BorderLayout(15, 0));
		panelInferior.setOpaque(false);

		JLabel lblTemporada = new JLabel("Temporada inicial 2026/27", SwingConstants.CENTER);
		lblTemporada.setFont(new Font("Arial", Font.PLAIN, 14));
		lblTemporada.setForeground(Color.LIGHT_GRAY);

		JButton btnConfiguracion = crearBoton("CONFIGURACIÓN");
		btnConfiguracion.setFont(new Font("Arial", Font.BOLD, 12));
		btnConfiguracion.setPreferredSize(new Dimension(150, 32));
		btnConfiguracion.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

		btnConfiguracion.addActionListener(e -> {
			JDialogConfiguracion dialogo = new JDialogConfiguracion(this);
			dialogo.setVisible(true);
		});

		panelInferior.add(lblTemporada, BorderLayout.CENTER);
		panelInferior.add(btnConfiguracion, BorderLayout.EAST);

		panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

		// Acciones
		btnNuevaPartida.addActionListener(e -> {
		    JFrameCrearJugador ventana = new JFrameCrearJugador();
		    ventana.setVisible(true);
		});

		btnUniversoNBA.addActionListener(e -> {
			Navegacion.abrirUniversoNBA();
		});

		btnSalir.addActionListener(e -> {
			confirmarSalida();
		});

		return panelPrincipal;
	}
	
	private JButton crearBoton(String texto) {
		JButton btn = new JButton(texto);

		btn.setFont(new Font("Arial", Font.BOLD, 18));
		btn.setBackground(COLOR_DORADO);
		btn.setForeground(COLOR_FONDO);
		btn.setPreferredSize(new Dimension(260, 50));
		btn.setMaximumSize(new Dimension(260, 50));
		btn.setAlignmentX(Component.CENTER_ALIGNMENT);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		// Ratón
		btn.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (btn.isEnabled()) {
					btn.setBackground(COLOR_HOVER);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btn.setBackground(COLOR_DORADO);
			}
		});

		// Teclado
		btn.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER && btn.isEnabled()) {
					e.consume();
					btn.doClick();
				}
			}
		});
		return btn;
	}
	
	// Logo generado con IA mediante ChatGPT.
	// Archivo: resources/images/logo.png
	
	private ImageIcon cargarLogo() {
		ImageIcon iconoOriginal = new ImageIcon("resources/images/logo.png"); //La imagen del logo esta creada con AI

		if (iconoOriginal.getIconWidth() <= 0) {
			return null;
		}

		Image imagenLogo = iconoOriginal.getImage().getScaledInstance(160, -1, Image.SCALE_SMOOTH);

		return new ImageIcon(imagenLogo);
	}

	private void confirmarSalida() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres salir del juego?", "Salir", JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {
			Navegacion.cerrarAplicacion();
		}
	}
	
	private void actualizarBotonContinuar() {
		btnContinuar.setEnabled(false);

		Thread hiloConsulta = new Thread(() -> {
			try {
				GestorDB gestorDB = new GestorDB();
				gestorDB.crearBBDD();
				boolean hayPartida = gestorDB.obtenerUltimaPartida() != null;

				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable() || cargandoPartida) return;

					btnContinuar.setEnabled(hayPartida);

					if (hayPartida) {
						btnContinuar.setToolTipText("Elegir una partida guardada");
					} else {
						btnContinuar.setToolTipText("Todavía no hay una partida guardada.");
					}
				});
			} catch (IOException | ClassNotFoundException | SQLException e) {
				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable() || cargandoPartida) return;

					btnContinuar.setEnabled(false);
					btnContinuar.setToolTipText("No se ha podido consultar la partida guardada.");
				});
				e.printStackTrace();
			}
		}, "Comprobar-partida");

		hiloConsulta.start();
	}
	
	
	
	private void continuarPartida() {
		cargandoPartida = true;
		btnContinuar.setEnabled(false);

		Thread hiloConsulta = new Thread(() -> {
			try {
				GestorDB gestorDB = new GestorDB();
				gestorDB.crearBBDD();

				List<Partida> partidas = gestorDB.obtenerPartidas();

				
				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable()) return;

					if(partidas.isEmpty()) {
						JOptionPane.showMessageDialog(this, "Todavía no hay ninguna partida guardada.");
						finalizarCargaPartida();
						return;
					}

					JDialogPartidasGuardadas dialogo = new JDialogPartidasGuardadas(this, partidas);
					dialogo.setVisible(true);

					Partida partida = dialogo.getPartidaSeleccionada();
					if (partida == null) {
						finalizarCargaPartida();
						return;
					}

					cargarPartidaSeleccionada(gestorDB, partida);
				});
			} catch (IOException | ClassNotFoundException | SQLException e) {
				SwingUtilities.invokeLater(() -> mostrarErrorCarga(e));
			}
		}, "Consultar-partidas");

		hiloConsulta.start();
	}

	private void cargarPartidaSeleccionada(GestorDB gestorDB, Partida partida) {
		Thread hiloCarga = new Thread(() -> {
			try {
				List<Temporada> historial = gestorDB.obtenerTemporadas(partida.getId());

				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable()) return;

					JFrameCarrera ventana = new JFrameCarrera(gestorDB, partida, historial);
					ventana.setVisible(true);
					dispose();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> mostrarErrorCarga(e));
			}
		}, "Cargar-partida");

		hiloCarga.start();
	}

	private void mostrarErrorCarga(Exception e) {
		if (!isDisplayable()) return;

		JOptionPane.showMessageDialog(this, "No se ha podido cargar la partida: " + e.getMessage(),
				"Error al continuar", JOptionPane.ERROR_MESSAGE);
		finalizarCargaPartida();
	}

	private void finalizarCargaPartida() {
		cargandoPartida = false;
		actualizarBotonContinuar();
	}
	
}