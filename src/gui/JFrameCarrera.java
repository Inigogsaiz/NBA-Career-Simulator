package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
import javax.swing.SwingUtilities;

import db.GestorDB;
import domain.Partida;
import domain.SimuladorCarrera;
import domain.Temporada;

import java.awt.CardLayout;

public final class JFrameCarrera extends JFrame {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);

	private CardLayout tarjetas;
	private JPanel panelCentral;
	private JPanelResumenCarrera panelResumen;
	private JPanelAtributos panelAtributos;
	private JPanelHistorial panelHistorial;
	
	private transient final List<Temporada> temporadas = new ArrayList<>();
	private String equipoActual;
	private double ovrActual = 76;
	private transient final SimuladorCarrera simulador = new SimuladorCarrera();
	private int edadActual = 19;
	private int potencial;
	private int edadInicioMejora;
	private boolean estancado;
	private transient GestorDB gestorDB;
	private int idPartida;

	private JFrameCarrera() {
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
		panelAtributos.actualizarOvr(ovrActual);
	}
	
	public JFrameCarrera(String nombreJugador) throws IOException, ClassNotFoundException, SQLException {
		// Equipo de prueba hasta que el Draft pase el equipo seleccionado
		this(nombreJugador, "Celtics");
	}
	
	public JFrameCarrera(String nombreJugador, String equipoDraft) throws IOException, ClassNotFoundException, SQLException {
		this();
		equipoActual = equipoDraft;
		potencial = simulador.calcularPotencial(ovrActual);
		edadInicioMejora = simulador.calcularEdadInicioMejora(edadActual);

		gestorDB = new GestorDB();
		gestorDB.crearBBDD();
		idPartida = gestorDB.insertarPartida(nombreJugador, equipoActual, edadActual, ovrActual, potencial, edadInicioMejora, estancado);

		panelResumen.mostrarNombreJugador(nombreJugador);
		panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
	}
	
	public JFrameCarrera(GestorDB gestorDB, Partida partida, List<Temporada> historial) {
		this();

		this.gestorDB = gestorDB;
		idPartida = partida.getId();
		equipoActual = partida.getEquipoActual();
		edadActual = partida.getEdadActual();
		ovrActual = partida.getOvrActual();
		potencial = partida.getPotencial();
		edadInicioMejora = partida.getEdadInicioMejora();
		estancado = partida.isEstancado();

		panelResumen.mostrarNombreJugador(partida.getNombreJugador());
		panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
		panelAtributos.actualizarOvr(ovrActual);

		temporadas.addAll(historial);

		for (Temporada temporada : temporadas) {
			panelHistorial.añadirTemporada(temporada);
		}

		if (!temporadas.isEmpty()) {
			Temporada ultimaTemporada = temporadas.get(temporadas.size() - 1);
			panelResumen.mostrarTemporada(ultimaTemporada);
		}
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
		panelAtributos = new JPanelAtributos();
		panelCentral.add(panelAtributos, "atributos");
		panelHistorial = new JPanelHistorial();
		panelCentral.add(panelHistorial, "historial");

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
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonBorrarPartida());
		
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
			int añoInicio = 2026;

			if (!temporadas.isEmpty()) {
				Temporada ultimaTemporada = temporadas.get(temporadas.size() - 1);
				añoInicio = ultimaTemporada.getAñoInicio() + 1;
			}
			Temporada temporada = new Temporada(añoInicio, equipoActual, edadActual, ovrActual);

			JDialogProgreso dialogo = new JDialogProgreso(this, temporada);
			dialogo.setVisible(true);

			if (!dialogo.isCompletada()) return;

			boolean nuevoEstancado = simulador.calcularEstancamiento(edadActual, edadInicioMejora, estancado);
			double nuevoOvr = simulador.evolucionarOvr(ovrActual, potencial, edadActual,
					edadInicioMejora, nuevoEstancado, temporada.getMinutosTotales());

			temporada.setOvrFinal(nuevoOvr);
			guardarTemporadaEnSegundoPlano(temporada, nuevoEstancado, dialogo.isVerResultado());
			
		});

		return btnAvanzar;
	}
	
	private void guardarTemporadaEnSegundoPlano(Temporada temporada, boolean nuevoEstancado, boolean verResultado) {
		JDialog dialogoEspera = crearDialogoEspera("Guardar temporada", "Guardando la temporada...");

		Thread hiloGuardado = new Thread(() -> {
			try {
				gestorDB.guardarTemporada(idPartida, temporada, nuevoEstancado);

				SwingUtilities.invokeLater(() -> {
					estancado = nuevoEstancado;
					ovrActual = temporada.getOvrFinal();
					edadActual++;

					temporadas.add(temporada);
					panelHistorial.añadirTemporada(temporada);
					panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
					panelResumen.mostrarTemporada(temporada);
					panelAtributos.actualizarOvr(ovrActual);

					dialogoEspera.dispose();

					if (verResultado) {
						JDialogResultadoTemporada resultado = new JDialogResultadoTemporada(this, temporada);
						resultado.setVisible(true);
					}
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogoEspera.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido guardar la temporada: " + e.getMessage(),
							"Error al guardar", JOptionPane.ERROR_MESSAGE);
				});
			}
		}, "Guardar-temporada");

		hiloGuardado.start();
		dialogoEspera.setVisible(true);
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
	
	private JButton crearBotonBorrarPartida() {
		JButton btnBorrar = crearBotonAccion("BORRAR PARTIDA");

		btnBorrar.addActionListener(e -> {
			int respuesta = JOptionPane.showConfirmDialog(this,
					"¿Quieres borrar esta carrera y todas sus temporadas?",
					"Borrar partida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (respuesta == JOptionPane.YES_OPTION) {
				borrarPartidaActual();
			}
		});

		return btnBorrar;
	}
	
	private JDialog crearDialogoEspera(String titulo, String mensaje) {
		JDialog dialogo = new JDialog(this, titulo, true);
		dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

		JLabel lblMensaje = new JLabel(mensaje);
		lblMensaje.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
		dialogo.add(lblMensaje);
		dialogo.pack();
		dialogo.setLocationRelativeTo(this);

		return dialogo;
	}
	
	private void borrarPartidaActual() {
		JDialog dialogo = crearDialogoEspera("Borrar partida", "Borrando la partida...");

		Thread hiloBorrado = new Thread(() -> {
			try {
				gestorDB.borrarPartida(idPartida);

				SwingUtilities.invokeLater(() -> {
					dialogo.dispose();
					Navegacion.mostrarMenuPrincipal();
					dispose();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogo.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido borrar la partida: " + e.getMessage(),
							"Error al borrar", JOptionPane.ERROR_MESSAGE);
				});
			}
		}, "Borrar-partida");

		hiloBorrado.start();
		dialogo.setVisible(true);
	}
}