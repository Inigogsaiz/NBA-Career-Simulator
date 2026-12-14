package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import domain.Temporada;

public final class JPanelHistorial extends JPanel {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_ALTERNO = new Color(22, 36, 55);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private JLabel lblDetalle = new JLabel("Elige una temporada para ver sus datos.", SwingConstants.CENTER);
	private DefaultTableModel modelo;
	private final JComboBox<String> comboTemporadas = new JComboBox<>();
	private final ArrayList<Temporada> temporadas = new ArrayList<>();
	private final JComboBox<String> comboEstadisticas = new JComboBox<>(new String[] {"Sin filtro", "PTS", "REB", "AST", "ROB", "TAP", "MIN"});

	public JPanelHistorial() {
		setLayout(new BorderLayout(0, 20));
		setBackground(COLOR_FONDO);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JLabel lblTitulo = new JLabel("HISTORIAL DE CARRERA");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitulo.setForeground(Color.WHITE);
		
		JTable tabla = crearTablaHistorial();
		tabla.setAutoCreateRowSorter(true);

		comboTemporadas.setFont(new Font("Arial", Font.BOLD, 14));
		comboTemporadas.setBackground(COLOR_TARJETA);
		comboTemporadas.setForeground(Color.WHITE);
		comboTemporadas.setBorder(BorderFactory.createLineBorder(COLOR_DORADO));
		comboTemporadas.addItem("Todas las temporadas");

		comboEstadisticas.setFont(comboTemporadas.getFont());
		comboEstadisticas.setBackground(COLOR_TARJETA);
		comboEstadisticas.setForeground(Color.WHITE);
		comboEstadisticas.setBorder(BorderFactory.createLineBorder(COLOR_DORADO));

		JLabel lblAnio = new JLabel("Año");
		lblAnio.setForeground(Color.WHITE);

		JLabel lblEstadistica = new JLabel("Top 5 por media de partido");
		lblEstadistica.setForeground(Color.WHITE);

		JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		panelFiltros.setOpaque(false);
		panelFiltros.add(lblAnio);
		panelFiltros.add(comboTemporadas);
		panelFiltros.add(lblEstadistica);
		panelFiltros.add(comboEstadisticas);

		JPanel panelCabecera = new JPanel(new BorderLayout(0, 8));
		panelCabecera.setOpaque(false);
		panelCabecera.add(lblTitulo, BorderLayout.NORTH);
		panelCabecera.add(panelFiltros, BorderLayout.CENTER);
		add(panelCabecera, BorderLayout.NORTH);

		comboTemporadas.addActionListener(e -> aplicarFiltros());
		comboEstadisticas.addActionListener(e -> aplicarFiltros());

		JScrollPane scrollTabla = new JScrollPane(tabla);
		scrollTabla.setBorder(BorderFactory.createEmptyBorder());
		scrollTabla.getViewport().setBackground(COLOR_TARJETA);

		add(scrollTabla, BorderLayout.CENTER);

		JLabel lblAviso = new JLabel("Estadísticas por partido - OVR al final de cada temporada", SwingConstants.CENTER);
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 13));
		lblAviso.setForeground(Color.LIGHT_GRAY);

		lblDetalle.setFont(new Font("Arial", Font.PLAIN, 13));
		lblDetalle.setForeground(Color.WHITE);

		JPanel panelInferior = new JPanel(new GridLayout(2, 1, 0, 8));
		panelInferior.setOpaque(false);
		panelInferior.add(lblDetalle);
		panelInferior.add(lblAviso);

		add(panelInferior, BorderLayout.SOUTH);
	}

	//IAG (herramienta: ChatGPT/Codex) Lo hemos usado como ayuda para la creacion de la tabla
	
	private JTable crearTablaHistorial() {

		// Datos de ejemplo
		String[] columnas = {"TEMPORADA", "EQUIPO", "PJ", "MIN", "PTS", "REB", "AST", "ROB", "TAP", "OVR", "Δ OVR"};

		
		
		modelo = new DefaultTableModel(columnas, 0) {

			private static final long serialVersionUID = 1L;
			
			@Override
			public Class<?> getColumnClass(int columna) {
				if (columna < 2) return String.class;
				if (columna == 2 || columna == 9 || columna == 10) return Integer.class;
				return Double.class;
			}
			
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		// Tabla
		JTable tabla = new JTable(modelo);
		tabla.setFont(new Font("Arial", Font.PLAIN, 14));
		tabla.setRowHeight(38);
		tabla.setBackground(COLOR_TARJETA);
		tabla.setForeground(Color.WHITE);
		tabla.setGridColor(COLOR_FONDO);
		tabla.setShowVerticalLines(false);
		tabla.setSelectionBackground(new Color(58, 75, 98));
		tabla.setSelectionForeground(Color.WHITE);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setFillsViewportHeight(true);
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		// Cabecera
		tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
		tabla.getTableHeader().setBackground(COLOR_DORADO);
		tabla.getTableHeader().setForeground(COLOR_FONDO);
		tabla.getTableHeader().setReorderingAllowed(false);

		// Celdas
		DefaultTableCellRenderer render = new DefaultTableCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado, boolean foco, int fila, int columna) {
				super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);

				setHorizontalAlignment(columna < 2 ? SwingConstants.LEFT : SwingConstants.CENTER);

				if (valor == null) {
					setText("-");
				} else if (valor instanceof Double) {
					setText(valor.toString());
				}

				if (!seleccionado) {
					setBackground(fila % 2 == 0 ? COLOR_TARJETA : COLOR_ALTERNO);
					setForeground(Color.WHITE);
				}

				if (columna == 10 && valor instanceof Integer) {
					int cambio = (Integer) valor;
					setText(cambio > 0 ? "+" + cambio : String.valueOf(cambio));

					if (!seleccionado) {
						if (cambio > 0) {
							setForeground(new Color(130, 210, 160));
						} else if (cambio < 0) {
							setForeground(new Color(240, 140, 140));
						}
					}
				}

				return this;
			}
		};

		for (int i = 0; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setCellRenderer(render);
			tabla.getColumnModel().getColumn(i).setPreferredWidth(50);
		}

		tabla.getColumnModel().getColumn(0).setPreferredWidth(100);
		tabla.getColumnModel().getColumn(1).setPreferredWidth(140);

		tabla.getSelectionModel().addListSelectionListener(e -> {
			if (e.getValueIsAdjusting()) return;

			int fila = tabla.getSelectedRow();

			if (fila < 0) {
				lblDetalle.setText("Elige una temporada para ver sus datos.");
				return;
			}

			int filaModelo = tabla.convertRowIndexToModel(fila);

			lblDetalle.setText(modelo.getValueAt(filaModelo, 0) +
					" | " + modelo.getValueAt(filaModelo, 1)
					+ " | " + modelo.getValueAt(filaModelo, 2) + " partidos | OVR " + modelo.getValueAt(filaModelo, 9));
		});
		
		return tabla;
	}
	
	public void añadirTemporada(Temporada temporada) {
		temporadas.add(temporada);
		comboTemporadas.addItem(temporada.getNombreTemporada());
		aplicarFiltros();
	}
	
	public void mostrarFila(Temporada temporada) {
		int partidos = temporada.getPartidosJugados();
		int ovrInicial = (int) Math.round(temporada.getOvrInicial());
		int ovrFinal = (int) Math.round(temporada.getOvrFinal());

		modelo.addRow(new Object[] {
			temporada.getNombreTemporada(),
			temporada.getEquipo(),
			partidos,
			calcularMedia(temporada.getMinutosTotales(), partidos),
			calcularMedia(temporada.getPuntosTotales(), partidos),
			calcularMedia(temporada.getRebotesTotales(), partidos),
			calcularMedia(temporada.getAsistenciasTotales(), partidos),
			calcularMedia(temporada.getRobosTotales(), partidos),
			calcularMedia(temporada.getTaponesTotales(), partidos),
			ovrFinal,
			ovrFinal - ovrInicial
		});
	}
	
	private void aplicarFiltros() {
		modelo.setRowCount(0);

		String anioElegido = (String) comboTemporadas.getSelectedItem();
		boolean todosLosAnios = comboTemporadas.getSelectedIndex() == 0;

		for (Temporada temporada : temporadas) {
			if (todosLosAnios || temporada.getNombreTemporada().equals(anioElegido)) {
				mostrarFila(temporada);
			}
		}

		if (comboEstadisticas.getSelectedIndex() == 0) {
			return;
		}

		String estadistica = (String) comboEstadisticas.getSelectedItem();
		int columna = modelo.findColumn(estadistica);
		int temporadasMostradas = 0;

		for (int puesto = 0; puesto < 5 && puesto < modelo.getRowCount(); puesto++) {
			int filaMejor = -1;
			double mejorMedia = -1;

			for (int fila = puesto; fila < modelo.getRowCount(); fila++) {
				Double media = (Double) modelo.getValueAt(fila, columna);

				if (media != null && media > mejorMedia) {
					mejorMedia = media;
					filaMejor = fila;
				}
			}

			if (filaMejor == -1) {
				break;
			}

			modelo.moveRow(filaMejor, filaMejor, puesto);
			temporadasMostradas++;
		}

		modelo.setRowCount(temporadasMostradas);
	}

	private Double calcularMedia(int total, int partidos) {
		if (partidos == 0) return null;

		double media = (double) total / partidos;
		return Math.round(media * 10) / 10.0;
	}
}