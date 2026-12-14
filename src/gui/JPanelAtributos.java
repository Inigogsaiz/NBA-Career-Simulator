package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public final class JPanelAtributos extends JPanel {

	private static final long serialVersionUID = 1L;

	// Colores
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	
	private JLabel lblOVR;
	private final java.util.List<JProgressBar> barras = new java.util.ArrayList<>();
	private JLabel lblAviso;

	public JPanelAtributos() {
		setLayout(new BorderLayout(0, 20));
		setBackground(COLOR_FONDO);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Cabecera
		JPanel panelCabecera = new JPanel(new BorderLayout());
		panelCabecera.setOpaque(false);

		JLabel lblTitulo = new JLabel("ATRIBUTOS");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitulo.setForeground(Color.WHITE);

		lblOVR = new JLabel();
		lblOVR.setFont(new Font("Arial", Font.BOLD, 24));
		lblOVR.setForeground(COLOR_DORADO);

		panelCabecera.add(lblTitulo, BorderLayout.WEST);
		panelCabecera.add(lblOVR, BorderLayout.EAST);

		add(panelCabecera, BorderLayout.NORTH);

		// Atributos
		JPanel panelBarras = new JPanel(new GridLayout(6, 1, 0, 12));
		panelBarras.setOpaque(false);

		panelBarras.add(crearFilaAtributo("TIRO", 0));
		panelBarras.add(crearFilaAtributo("FINALIZACIÓN", 0));
		panelBarras.add(crearFilaAtributo("PASE", 0));
		panelBarras.add(crearFilaAtributo("DEFENSA", 0));
		panelBarras.add(crearFilaAtributo("REBOTE", 0));
		panelBarras.add(crearFilaAtributo("FÍSICO", 0));

		add(panelBarras, BorderLayout.CENTER);

		lblAviso = new JLabel("Sin atributos de formación guardados", SwingConstants.CENTER);
		lblAviso.setFont(new Font("Arial", Font.PLAIN, 13));
		lblAviso.setForeground(Color.LIGHT_GRAY);

		add(lblAviso, BorderLayout.SOUTH);
	}

	private JPanel crearFilaAtributo(String nombre, int valor) {
		JPanel panelFila = new JPanel(new BorderLayout(15, 0));
		panelFila.setBackground(COLOR_TARJETA);
		panelFila.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		JLabel lblNombre = new JLabel(nombre);
		lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
		lblNombre.setForeground(Color.WHITE);
		lblNombre.setPreferredSize(new Dimension(130, 24));

		JProgressBar barra = new JProgressBar(0, 99);
		barra.setValue(valor);
		barra.setStringPainted(true);
		barra.setString("—");
		barras.add(barra);
		barra.setFont(new Font("Arial", Font.BOLD, 12));
		barra.setForeground(COLOR_DORADO);
		barra.setBackground(COLOR_FONDO);
		barra.setBorderPainted(false);

		panelFila.add(lblNombre, BorderLayout.WEST);
		panelFila.add(barra, BorderLayout.CENTER);

		return panelFila;
	}
	
    public void cargarFormacion(int idPartida) {
        try {
            db.CreacionDAO.Atributos a = new db.CreacionDAO().atributosPartida(idPartida);
            if (a == null) return;
            int[] valores = {a.tiro(),a.finalizacion(),a.pase(),a.defensa(),a.rebote(),a.fisico()};
            for (int i=0;i<valores.length;i++) {
                barras.get(i).setValue(valores[i]);
                barras.get(i).setString(valores[i]+" / 99");
            }
            lblAviso.setText("Atributos al finalizar la formación");
        } catch (java.io.IOException | ClassNotFoundException | java.sql.SQLException e) {
            lblAviso.setText("No se pudieron cargar los atributos");
            System.err.println(e.getMessage());
        }
    }
	public void actualizarOvr(double ovr) {
		lblOVR.setText("OVR " + Math.round(ovr));
	}
}