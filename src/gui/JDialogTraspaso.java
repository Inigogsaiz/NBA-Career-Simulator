package gui;

import javax.swing.*;
import java.awt.*;
import domain.Traspaso;

public class JDialogTraspaso extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
    private static final Color COLOR_TARJETA = new Color(26, 42, 65);
    private static final Color COLOR_DORADO = new Color(220, 170, 75);

	public JDialogTraspaso(JFrame parent, Traspaso traspaso) {
		this(parent, traspaso.getEquipoAnterior(), traspaso.getEquipoNuevo(), traspaso.getDetalles());
	}
	
	public JDialogTraspaso(JFrame parent, String equipoAnterior, String nuevoEquipo, String detalles) {
        super(parent, "Notificación de Traspaso", true);
        setLayout(new BorderLayout(15, 15));
        setSize(400, 250);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);

        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));
        panelCentral.setBackground(COLOR_TARJETA);
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblAlerta = new JLabel("¡Has sido traspasado!");
        lblAlerta.setFont(new Font("Arial", Font.BOLD, 18));
        lblAlerta.setForeground(COLOR_DORADO);
        lblAlerta.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEquipos = new JLabel("De: " + equipoAnterior + " ➔ A: " + nuevoEquipo);
        lblEquipos.setFont(new Font("Arial", Font.PLAIN, 14));
        lblEquipos.setForeground(Color.WHITE);
        lblEquipos.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea txtDetalles = new JTextArea(detalles);
        txtDetalles.setWrapStyleWord(true);
        txtDetalles.setLineWrap(true);
        txtDetalles.setOpaque(false);
        txtDetalles.setEditable(false);
        txtDetalles.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDetalles.setForeground(Color.LIGHT_GRAY);
        txtDetalles.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));

        panelCentral.add(lblAlerta);
        panelCentral.add(Box.createVerticalStrut(10));
        panelCentral.add(lblEquipos);
        panelCentral.add(txtDetalles);

        JButton btnEntendido = new JButton("Empacar maletas");
        btnEntendido.setFont(new Font("Arial", Font.BOLD, 14));
        btnEntendido.setBackground(COLOR_DORADO);
        btnEntendido.setForeground(COLOR_FONDO);
        btnEntendido.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnEntendido.addActionListener(e -> dispose());

        JPanel panelSur = new JPanel();
        panelSur.setBackground(COLOR_FONDO);
        panelSur.add(btnEntendido);

        add(panelCentral, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);
    }
}