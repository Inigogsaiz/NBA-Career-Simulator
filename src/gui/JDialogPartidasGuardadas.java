package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import domain.Partida;

public final class JDialogPartidasGuardadas extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_OSCURO = new Color(22, 36, 55);

	private transient Partida partidaSeleccionada;

	public JDialogPartidasGuardadas(JFrame ventanaPadre, List<Partida> partidas) {
		super(ventanaPadre, "Partidas guardadas", true);

		List<Partida> partidasMostradas = new ArrayList<>(partidas);
		String[] columnas = { "ID", "Jugador", "Equipo", "Edad", "OVR" };

		DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int columna) {
				if (columna == 0 || columna == 3 || columna == 4) {
					return Integer.class;
				}

				return String.class;
			}
		};

		for (Partida partida : partidasMostradas) {
			modelo.addRow(new Object[] {
				partida.getId(),
				partida.getNombreJugador(),
				partida.getEquipoActual(),
				partida.getEdadActual(),
				(int) Math.round(partida.getOvrActual())
			});
		}

		JTable tabla = new JTable(modelo);
		tabla.setAutoCreateRowSorter(true);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setFillsViewportHeight(true);
		tabla.setRowHeight(26);
		
		tabla.setFont(new Font("Arial", Font.PLAIN, 14));
		tabla.setBackground(COLOR_TARJETA);
		tabla.setForeground(Color.WHITE);
		tabla.setSelectionBackground(new Color(58, 75, 98));
		tabla.setSelectionForeground(Color.WHITE);
		tabla.setShowVerticalLines(false);
		tabla.setGridColor(COLOR_FONDO);

		tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
		tabla.getTableHeader().setBackground(COLOR_DORADO);
		tabla.getTableHeader().setForeground(COLOR_FONDO);
		tabla.getTableHeader().setReorderingAllowed(false);

		tabla.getColumnModel().getColumn(0).setMaxWidth(55);
		tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
		tabla.getColumnModel().getColumn(2).setPreferredWidth(250);
		tabla.getColumnModel().getColumn(3).setMaxWidth(65);
		tabla.getColumnModel().getColumn(4).setMaxWidth(65);

		DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor,
					boolean seleccionado, boolean foco, int fila, int columna) {
				super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);

				if (columna == 1 || columna == 2) {
					setHorizontalAlignment(SwingConstants.LEFT);
				} else {
					setHorizontalAlignment(SwingConstants.CENTER);
				}

				if (!seleccionado) {
					setForeground(Color.WHITE);
					setBackground(COLOR_TARJETA);
					if (fila % 2 != 0) {
						setBackground(COLOR_OSCURO);
					}
				}

				return this;
			}
		};

		for (int i = 0; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setCellRenderer(render);
		}

		JLabel lblTitulo = new JLabel("PARTIDAS GUARDADAS");
		lblTitulo.setForeground(COLOR_DORADO);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));

		JButton btnCargar = new JButton("CARGAR PARTIDA");
		btnCargar.setEnabled(false);
		btnCargar.setBackground(COLOR_DORADO);
		btnCargar.setForeground(COLOR_FONDO);

		tabla.getSelectionModel().addListSelectionListener(e -> {
			btnCargar.setEnabled(tabla.getSelectedRow() >= 0);
		});

		btnCargar.addActionListener(e -> {
			int filaVista = tabla.getSelectedRow();
			if (filaVista >= 0) {
				int filaModelo = tabla.convertRowIndexToModel(filaVista);
				partidaSeleccionada = partidasMostradas.get(filaModelo);
				dispose();
			}
		});

		JButton btnVolver = new JButton("VOLVER");
		btnVolver.addActionListener(e -> dispose());

		for (JButton boton : new JButton[] { btnVolver, btnCargar }) {
			boton.setFont(new Font("Arial", Font.BOLD, 14));
			boton.setBackground(COLOR_DORADO);
			boton.setForeground(COLOR_FONDO);
			boton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
			boton.setPreferredSize(new Dimension(165, 38));
		}

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		
		panelBotones.setOpaque(false);
		panelBotones.add(btnVolver);
		panelBotones.add(btnCargar);

		JPanel panelPrincipal = new JPanel(new BorderLayout(0, 14));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
		panelPrincipal.setBackground(COLOR_FONDO);
		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);
		JScrollPane scrollTabla = new JScrollPane(tabla);
		scrollTabla.setBorder(BorderFactory.createEmptyBorder());
		scrollTabla.getViewport().setBackground(COLOR_TARJETA);
		panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		setContentPane(panelPrincipal);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(680, 380);
		setLocationRelativeTo(ventanaPadre);
	}

	public Partida getPartidaSeleccionada() {
		return partidaSeleccionada;
	}
}