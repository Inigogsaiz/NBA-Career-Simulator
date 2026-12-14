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
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import domain.Contrato;
import domain.Evento;
import domain.Retirada;
import domain.Traspaso;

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

import javax.swing.plaf.basic.BasicButtonUI;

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
	
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private String nombreJugador;
	private transient Contrato contratoActual;
	private transient final List<Evento> eventosCarrera = new ArrayList<>();
	private transient final List<Traspaso> traspasosCarrera = new ArrayList<>();
	private transient Retirada retirada;
	private transient final Random randomCarrera = new Random();
	private JButton btnAvanzar;
	private JButton btnContrato;
	private JButton btnRetirarse;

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
		this.nombreJugador = nombreJugador;
		equipoActual = equipoDraft;
		potencial = simulador.calcularPotencial(ovrActual);
		edadInicioMejora = simulador.calcularEdadInicioMejora(edadActual);

		gestorDB = new GestorDB();
		gestorDB.crearBBDD();
		idPartida = gestorDB.insertarPartida(nombreJugador, equipoActual, edadActual, ovrActual, potencial, edadInicioMejora, estancado);
		contratoActual = Contrato.crearContratoRookie(idPartida, equipoActual, 2026);
		gestorDB.insertarContrato(contratoActual);

		panelResumen.mostrarNombreJugador(nombreJugador);
		panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
	}
	
	public JFrameCarrera(GestorDB gestorDB, Partida partida, List<Temporada> historial) {
		this();

		this.gestorDB = gestorDB;
		idPartida = partida.getId();
		panelAtributos.cargarFormacion(idPartida);
		this.nombreJugador = partida.getNombreJugador();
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
		//Carga en segundo plano de contrato, eventos, traspasos y retirada
		cargarDatosCarreraEnSegundoPlano();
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
		panelNavegacion.add(Box.createVerticalStrut(10));
		panelNavegacion.add(crearBotonContrato());
		panelNavegacion.add(Box.createVerticalStrut(12));
		panelNavegacion.add(crearBotonRetirarse());
		panelNavegacion.add(Box.createVerticalStrut(12));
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
		
		btn.setUI(new BasicButtonUI());
		btn.setOpaque(true);
		btn.setContentAreaFilled(true);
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
		btnAvanzar = new JButton("AVANZAR CARRERA");
		
		btnAvanzar.setUI(new BasicButtonUI());
		btnAvanzar.setOpaque(true);
		btnAvanzar.setContentAreaFilled(true);
		btnAvanzar.setFont(new Font("Arial", Font.BOLD, 14));
		btnAvanzar.setBackground(COLOR_DORADO);
		btnAvanzar.setForeground(COLOR_FONDO);
		btnAvanzar.setPreferredSize(new Dimension(170, 45));
		btnAvanzar.setMaximumSize(new Dimension(170, 45));
		btnAvanzar.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnAvanzar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		btnAvanzar.addActionListener(e -> {
			int anioInicio = 2026;

			if (!temporadas.isEmpty()) {
				Temporada ultimaTemporada = temporadas.get(temporadas.size() - 1);
				anioInicio = ultimaTemporada.getAnioInicio() + 1;
			}
			Temporada temporada = new Temporada(anioInicio, equipoActual, edadActual, ovrActual);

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
					
					//Gestion post-temporada
					procesarPostTemporada(temporada);
					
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
		
		btnConfiguracion.setUI(new BasicButtonUI());
		btnConfiguracion.setOpaque(true);
		btnConfiguracion.setContentAreaFilled(true);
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
		
		btn.setUI(new BasicButtonUI());
		btn.setOpaque(true);
		btn.setContentAreaFilled(true);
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
	
	private JButton crearBotonContrato() {
		btnContrato = crearBotonAccion("MI CONTRATO");
		btnContrato.setPreferredSize(new Dimension(170, 40));
		btnContrato.setMaximumSize(new Dimension(170, 40));
		btnContrato.addActionListener(e -> abrirDialogoContrato());
		return btnContrato;
	}

	private JButton crearBotonRetirarse() {
		btnRetirarse = crearBotonAccion("RETIRARSE");
		btnRetirarse.setPreferredSize(new Dimension(170, 40));
		btnRetirarse.setMaximumSize(new Dimension(170, 40));
		btnRetirarse.addActionListener(e -> abrirDialogoRetirada(false));
		return btnRetirarse;
	}

	private void cargarDatosCarreraEnSegundoPlano() {
		Thread hiloCarga = new Thread(() -> {
			try {
				Contrato contrato = gestorDB.obtenerContratoActivo(idPartida);
				List<Evento> eventos = gestorDB.obtenerEventos(idPartida);
				List<Traspaso> traspasos = gestorDB.obtenerTraspasos(idPartida);
				Retirada ret = gestorDB.obtenerRetirada(idPartida);

				if (contrato == null && ret == null) {
					int anioInicio = temporadas.isEmpty() ? 2026 : temporadas.get(temporadas.size() - 1).getAnioInicio() + 1;
					contrato = Contrato.crearContratoRookie(idPartida, equipoActual, anioInicio);
					gestorDB.insertarContrato(contrato);
				}

				Contrato contratoCargado = contrato;
				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable()) return;
					contratoActual = contratoCargado;
					eventosCarrera.clear();
					eventosCarrera.addAll(eventos);
					traspasosCarrera.clear();
					traspasosCarrera.addAll(traspasos);
					retirada = ret;
					actualizarEstadoRetiradaUI();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
						"No se han podido cargar los datos de contrato y eventos: " + e.getMessage(),
						"Aviso de carga", JOptionPane.WARNING_MESSAGE));
			}
		}, "Cargar-datos-carrera");

		hiloCarga.start();
	}

	private void actualizarEstadoRetiradaUI() {
		if (retirada != null) {
			btnAvanzar.setEnabled(false);
			btnAvanzar.setText("RETIRADO");
			btnRetirarse.setText("VER RETIRADA");
		}
	}

	private void procesarPostTemporada(Temporada temporada) {
		if (retirada != null) {
			return;
		}

		// 1. Actualizar años restantes del contrato tras completar la temporada
		if (contratoActual != null && contratoActual.isActivo()) {
			contratoActual.consumirTemporada();
			actualizarContratoEnSegundoPlano(contratoActual, () -> continuarFlujoPostTemporada(temporada));
		} else {
			continuarFlujoPostTemporada(temporada);
		}
	}

	private void continuarFlujoPostTemporada(Temporada temporada) {
		// 2. Evento y decisión de carrera (80% probabilidad, o 100% en primera temporada)
		if (temporadas.size() == 1 || randomCarrera.nextInt(100) < 80) {
			Evento evento = Evento.generarEventoAleatorio(idPartida, temporada.getAnioInicio(),
					edadActual, ovrActual, equipoActual);
			JDialogEventos dialogoEvento = new JDialogEventos(this, evento);
			dialogoEvento.setVisible(true);

			if (dialogoEvento.isConfirmado()) {
				double nuevoOvr = Math.max(1.0, Math.min(99.0, ovrActual + evento.getImpactoOvrAplicado()));
				guardarEventoEnSegundoPlano(evento, nuevoOvr, () -> evaluarTraspasoYOfertas(temporada));
				return;
			}
		}

		evaluarTraspasoYOfertas(temporada);
	}

	private void evaluarTraspasoYOfertas(Temporada temporada) {
		// 3. Posible traspaso si tiene contrato activo en la NBA
		if (contratoActual != null && contratoActual.isActivo()
				&& !Contrato.esEquipoEuropeo(equipoActual) && randomCarrera.nextInt(100) < 20) {
			Traspaso traspaso = Traspaso.generarTraspaso(idPartida, temporada.getAnioInicio(),
					equipoActual, ovrActual, false);
			JDialogTraspaso dialogoTraspaso = new JDialogTraspaso(this, traspaso);
			dialogoTraspaso.setVisible(true);

			registrarTraspasoEnSegundoPlano(traspaso, () -> evaluarAgenciaLibreYRetirada(temporada));
			return;
		}

		evaluarAgenciaLibreYRetirada(temporada);
	}

	private void evaluarAgenciaLibreYRetirada(Temporada temporada) {
		// 4. Comprobar retirada automática por edad avanzada o retirada voluntaria veterana
		boolean forzada = edadActual >= 40 || (edadActual >= 35 && ovrActual < 62);
		if (forzada) {
			abrirDialogoRetirada(true);
			return;
		}

		if (edadActual >= 35 && randomCarrera.nextInt(100) < 35) {
			Retirada candidata = Retirada.generarDesdeHistorial(idPartida, nombreJugador, equipoActual,
					edadActual, ovrActual, temporada.getAnioInicio(), temporadas, false);
			JDialogRetirada dialogoRetiro = new JDialogRetirada(this, candidata, true, false);
			dialogoRetiro.setVisible(true);

			if (dialogoRetiro.isConfirmada()) {
				guardarRetiradaEnSegundoPlano(candidata);
				return;
			}
		}

		// 5. Si el contrato ha expirado, abrir ofertas de agencia libre (NBA y Europa)
		if (contratoActual == null || !contratoActual.isActivo() || contratoActual.getAniosRestantes() <= 0) {
			List<Contrato> ofertas = Contrato.generarOfertas(idPartida, equipoActual, ovrActual,
					edadActual, temporada.getAnioInicio() + 1);
			JDialogOfertas dialogoOfertas = new JDialogOfertas(this, ofertas, true);
			dialogoOfertas.setVisible(true);

			Contrato elegido = dialogoOfertas.getOfertaAceptada();
			if (elegido == null && !ofertas.isEmpty()) {
				elegido = ofertas.get(0);
			}
			if (elegido != null) {
				firmarContratoEnSegundoPlano(elegido, null);
			}
		}
	}

	private void actualizarContratoEnSegundoPlano(Contrato contrato, Runnable alFinalizar) {
		Thread hilo = new Thread(() -> {
			try {
				gestorDB.actualizarContrato(contrato);
				SwingUtilities.invokeLater(() -> {
					if (alFinalizar != null) alFinalizar.run();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					JOptionPane.showMessageDialog(this, "Error al actualizar contrato: " + e.getMessage(),
							"Error de base de datos", JOptionPane.ERROR_MESSAGE);
					if (alFinalizar != null) alFinalizar.run();
				});
			}
		}, "Actualizar-contrato");
		hilo.start();
	}

	private void guardarEventoEnSegundoPlano(Evento evento, double nuevoOvr, Runnable alFinalizar) {
		JDialog dialogoEspera = crearDialogoEspera("Guardar evento", "Registrando decisión de carrera...");
		Thread hilo = new Thread(() -> {
			try {
				gestorDB.guardarEvento(evento, nuevoOvr);
				SwingUtilities.invokeLater(() -> {
					ovrActual = nuevoOvr;
					eventosCarrera.add(0, evento);
					panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
					panelAtributos.actualizarOvr(ovrActual);
					dialogoEspera.dispose();
					if (alFinalizar != null) alFinalizar.run();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogoEspera.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido guardar el evento: " + e.getMessage(),
							"Error al guardar", JOptionPane.ERROR_MESSAGE);
					if (alFinalizar != null) alFinalizar.run();
				});
			}
		}, "Guardar-evento");
		hilo.start();
		dialogoEspera.setVisible(true);
	}

	private void registrarTraspasoEnSegundoPlano(Traspaso traspaso, Runnable alFinalizar) {
		JDialog dialogoEspera = crearDialogoEspera("Registrar traspaso", "Actualizando equipo y contrato...");
		Thread hilo = new Thread(() -> {
			try {
				gestorDB.registrarTraspaso(traspaso);
				SwingUtilities.invokeLater(() -> {
					equipoActual = traspaso.getEquipoNuevo();
					if (contratoActual != null) {
						contratoActual.setEquipo(traspaso.getEquipoNuevo());
					}
					traspasosCarrera.add(0, traspaso);
					panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
					dialogoEspera.dispose();
					if (alFinalizar != null) alFinalizar.run();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogoEspera.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido registrar el traspaso: " + e.getMessage(),
							"Error de traspaso", JOptionPane.ERROR_MESSAGE);
					if (alFinalizar != null) alFinalizar.run();
				});
			}
		}, "Registrar-traspaso");
		hilo.start();
		dialogoEspera.setVisible(true);
	}

	private void firmarContratoEnSegundoPlano(Contrato nuevoContrato, Runnable alFinalizar) {
		JDialog dialogoEspera = crearDialogoEspera("Firmar contrato", "Guardando nuevo contrato...");
		Thread hilo = new Thread(() -> {
			try {
				Contrato guardado = gestorDB.insertarContrato(nuevoContrato);
				SwingUtilities.invokeLater(() -> {
					contratoActual = guardado;
					equipoActual = guardado.getEquipo();
					panelResumen.actualizarFicha(edadActual, equipoActual, ovrActual);
					dialogoEspera.dispose();
					if (alFinalizar != null) alFinalizar.run();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogoEspera.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido guardar el contrato: " + e.getMessage(),
							"Error de contrato", JOptionPane.ERROR_MESSAGE);
					if (alFinalizar != null) alFinalizar.run();
				});
			}
		}, "Firmar-contrato");
		hilo.start();
		dialogoEspera.setVisible(true);
	}

	private void abrirDialogoRetirada(boolean forzadaPorEdad) {
		if (retirada != null) {
			JDialogRetirada dialogo = new JDialogRetirada(this, retirada, false, true);
			dialogo.setVisible(true);
			return;
		}

		int anioActual = temporadas.isEmpty() ? 2026 : temporadas.get(temporadas.size() - 1).getAnioInicio();
		Retirada candidata = Retirada.generarDesdeHistorial(idPartida, nombreJugador, equipoActual,
				edadActual, ovrActual, anioActual, temporadas, forzadaPorEdad);

		JDialogRetirada dialogo = new JDialogRetirada(this, candidata, !forzadaPorEdad, false);
		dialogo.setVisible(true);

		if (dialogo.isConfirmada()) {
			guardarRetiradaEnSegundoPlano(candidata);
		}
	}

	private void guardarRetiradaEnSegundoPlano(Retirada ret) {
		JDialog dialogoEspera = crearDialogoEspera("Guardar retirada", "Archivando carrera en la base de datos...");
		Thread hilo = new Thread(() -> {
			try {
				gestorDB.guardarRetirada(ret);
				SwingUtilities.invokeLater(() -> {
					retirada = ret;
					if (contratoActual != null) {
						contratoActual.setActivo(false);
					}
					actualizarEstadoRetiradaUI();
					dialogoEspera.dispose();
					Navegacion.mostrarMenuPrincipal();
					dispose();
				});
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
					dialogoEspera.dispose();
					JOptionPane.showMessageDialog(this, "No se ha podido guardar la retirada: " + e.getMessage(),
							"Error al retirar", JOptionPane.ERROR_MESSAGE);
				});
			}
		}, "Guardar-retirada");
		hilo.start();
		dialogoEspera.setVisible(true);
	}

	private void abrirDialogoContrato() {
		JDialog dialogo = new JDialog(this, "Contrato, Eventos y Traspasos", true);
		dialogo.setSize(620, 500);
		dialogo.setLocationRelativeTo(this);

		JPanel panelPrincipal = new JPanel(new BorderLayout(12, 12));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Ficha del contrato actual
		JPanel panelContrato = new JPanel(new GridLayout(0, 1, 4, 4));
		panelContrato.setBackground(COLOR_TARJETA);
		panelContrato.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(COLOR_DORADO),
				"Contrato Actual", 0, 0, new Font("Arial", Font.BOLD, 14), COLOR_DORADO));

		JLabel lblContratoEquipo = new JLabel();
		JLabel lblContratoDetalle = new JLabel();
		lblContratoEquipo.setFont(new Font("Arial", Font.BOLD, 15));
		lblContratoEquipo.setForeground(Color.WHITE);
		lblContratoDetalle.setFont(new Font("Arial", Font.PLAIN, 13));
		lblContratoDetalle.setForeground(Color.LIGHT_GRAY);

		if (retirada != null) {
			lblContratoEquipo.setText("Carrera finalizada (" + retirada.getTipoRetirada() + ")");
			lblContratoDetalle.setText("Último equipo: " + equipoActual + " | Edad de retiro: " + retirada.getEdadRetirada() + " años");
		} else if (contratoActual != null && contratoActual.isActivo()) {
			lblContratoEquipo.setText(contratoActual.getEquipo() + " (" + contratoActual.getLiga() + ") - Rol: " + contratoActual.getRol());
			lblContratoDetalle.setText("Salario: " + contratoActual.getSalarioFormateado()
					+ " | Duración: " + contratoActual.getDuracionFormateada()
					+ " | Años restantes: " + contratoActual.getAniosRestantes());
		} else {
			lblContratoEquipo.setText("Agente Libre");
			lblContratoDetalle.setText("Sin contrato activo en este momento.");
		}

		panelContrato.add(lblContratoEquipo);
		panelContrato.add(lblContratoDetalle);
		panelPrincipal.add(panelContrato, BorderLayout.NORTH);

		// Registro de eventos y traspasos guardados en la BD
		StringBuilder sbRegistro = new StringBuilder();
		sbRegistro.append("=== TRASPASOS REGISTRADOS ===\n");
		if (traspasosCarrera.isEmpty()) {
			sbRegistro.append("Sin traspasos todavía.\n");
		} else {
			for (Traspaso t : traspasosCarrera) {
				sbRegistro.append("• [").append(t.getAnioInicio()).append("] ")
						.append(t.getEquipoAnterior()).append(" -> ").append(t.getEquipoNuevo())
						.append(": ").append(t.getDetalles()).append("\n");
			}
		}

		sbRegistro.append("\n=== EVENTOS Y DECISIONES ===\n");
		if (eventosCarrera.isEmpty()) {
			sbRegistro.append("Sin eventos registrados todavía.\n");
		} else {
			for (Evento ev : eventosCarrera) {
				String signo = ev.getImpactoOvrAplicado() >= 0 ? "+" : "";
				sbRegistro.append("• [").append(ev.getAnioInicio()).append("] ").append(ev.getTitulo())
						.append(" -> ").append(ev.getDecisionTomada())
						.append(" (").append(signo).append(ev.getImpactoOvrAplicado()).append(" OVR)\n");
			}
		}

		JTextArea txtRegistro = new JTextArea(sbRegistro.toString());
		txtRegistro.setEditable(false);
		txtRegistro.setLineWrap(true);
		txtRegistro.setWrapStyleWord(true);
		txtRegistro.setBackground(COLOR_TARJETA);
		txtRegistro.setForeground(Color.WHITE);
		txtRegistro.setFont(new Font("Arial", Font.PLAIN, 12));
		txtRegistro.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JScrollPane scroll = new JScrollPane(txtRegistro);
		scroll.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(COLOR_DORADO),
				"Historial de Decisiones y Movimientos", 0, 0, new Font("Arial", Font.BOLD, 13), COLOR_DORADO));
		panelPrincipal.add(scroll, BorderLayout.CENTER);

		// Botones de acción
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		panelBotones.setOpaque(false);

		JButton btnPedirTraspaso = new JButton("Pedir Traspaso");
		btnPedirTraspaso.setBackground(COLOR_TARJETA);
		btnPedirTraspaso.setForeground(Color.WHITE);
		btnPedirTraspaso.setEnabled(retirada == null && !Contrato.esEquipoEuropeo(equipoActual));
		btnPedirTraspaso.addActionListener(e -> {
			int anio = temporadas.isEmpty() ? 2026 : temporadas.get(temporadas.size() - 1).getAnioInicio();
			Traspaso traspaso = Traspaso.generarTraspaso(idPartida, anio, equipoActual, ovrActual, true);
			dialogo.dispose();
			JDialogTraspaso dlgTraspaso = new JDialogTraspaso(this, traspaso);
			dlgTraspaso.setVisible(true);
			registrarTraspasoEnSegundoPlano(traspaso, null);
		});

		JButton btnExplorarOfertas = new JButton("Explorar Ofertas");
		btnExplorarOfertas.setBackground(COLOR_TARJETA);
		btnExplorarOfertas.setForeground(Color.WHITE);
		btnExplorarOfertas.setEnabled(retirada == null);
		btnExplorarOfertas.addActionListener(e -> {
			if (contratoActual != null && contratoActual.isActivo() && contratoActual.getAniosRestantes() > 1) {
				JOptionPane.showMessageDialog(dialogo,
						"Todavía te quedan " + contratoActual.getAniosRestantes()
								+ " años de contrato con " + contratoActual.getEquipo()
								+ ". Podrás escuchar ofertas en tu último año o pedir un traspaso.",
						"Contrato vigente", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			int anioSiguiente = temporadas.isEmpty() ? 2026 : temporadas.get(temporadas.size() - 1).getAnioInicio() + 1;
			List<Contrato> ofertas = Contrato.generarOfertas(idPartida, equipoActual, ovrActual, edadActual, anioSiguiente);
			dialogo.dispose();
			JDialogOfertas dlgOfertas = new JDialogOfertas(this, ofertas, false);
			dlgOfertas.setVisible(true);
			if (dlgOfertas.getOfertaAceptada() != null) {
				firmarContratoEnSegundoPlano(dlgOfertas.getOfertaAceptada(), null);
			}
		});

		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setBackground(COLOR_DORADO);
		btnCerrar.setForeground(COLOR_FONDO);
		btnCerrar.setFont(new Font("Arial", Font.BOLD, 13));
		btnCerrar.addActionListener(e -> dialogo.dispose());

		panelBotones.add(btnPedirTraspaso);
		panelBotones.add(btnExplorarOfertas);
		panelBotones.add(btnCerrar);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		dialogo.setContentPane(panelPrincipal);
		dialogo.setVisible(true);
	}
}