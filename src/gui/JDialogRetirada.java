package gui;

import javax.swing.*;
import java.awt.*;
import domain.Retirada;

public class JDialogRetirada extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private boolean confirmada = false;

	public JDialogRetirada(JFrame parent, Retirada retirada, boolean permitirCancelar, boolean soloLectura) {
		this(parent, retirada.getTipoRetirada(), retirada.getResumenCarrera(),
				retirada.getEstadisticas(), permitirCancelar, soloLectura);
	}

	public JDialogRetirada(JFrame parent, String tipoRetirada, String resumenCarrera, String estadisticas) {
		this(parent, tipoRetirada, resumenCarrera, estadisticas, false, false);
	}

	private JDialogRetirada(JFrame parent, String tipoRetirada, String resumenCarrera, String estadisticas,
			boolean permitirCancelar, boolean soloLectura) {
        super(parent, "Retirada", true);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 450);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Fin de una era: " + tipoRetirada, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelDatos = new JPanel(new GridLayout(2, 1, 10, 10));
        panelDatos.setBackground(COLOR_FONDO);
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        //Resumen de la carrera
        JPanel panelResumen = new JPanel(new BorderLayout());
        panelResumen.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_DORADO),
                "Resumen de la carrera", 0, 0, new Font("Arial", Font.BOLD, 13), COLOR_DORADO));
        JTextArea txtResumen = new JTextArea(resumenCarrera);
        txtResumen.setWrapStyleWord(true);
        txtResumen.setLineWrap(true);
        txtResumen.setEditable(false);
        txtResumen.setBackground(COLOR_TARJETA);
        txtResumen.setForeground(Color.WHITE);
        txtResumen.setFont(new Font("Arial", Font.PLAIN, 13));
        txtResumen.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelResumen.add(new JScrollPane(txtResumen), BorderLayout.CENTER);

        //Estadisticas
        JPanel panelStats = new JPanel(new BorderLayout());
        panelStats.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_DORADO),
        		"Principales Logros y Estadísticas", 0, 0, new Font("Arial", Font.BOLD, 13), COLOR_DORADO));
        JTextArea txtStats = new JTextArea(estadisticas);
        txtStats.setEditable(false);
        panelStats.add(new JScrollPane(txtStats), BorderLayout.CENTER);

        panelDatos.add(panelResumen);
        panelDatos.add(panelStats);
        txtStats.setBackground(COLOR_TARJETA);
        txtStats.setForeground(Color.WHITE);
        txtStats.setFont(new Font("Arial", Font.PLAIN, 13));
        txtStats.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(panelDatos, BorderLayout.CENTER);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(COLOR_FONDO);

        if (soloLectura) {
            JButton btnCerrar = new JButton("Cerrar");
            btnCerrar.setFont(new Font("Arial", Font.BOLD, 14));
            btnCerrar.setBackground(COLOR_DORADO);
            btnCerrar.setForeground(COLOR_FONDO);
            btnCerrar.addActionListener(e -> dispose());
            panelSur.add(btnCerrar);
        } else {
            if (permitirCancelar) {
                JButton btnSeguir = new JButton("Seguir jugando");
                btnSeguir.setFont(new Font("Arial", Font.BOLD, 13));
                btnSeguir.setBackground(COLOR_TARJETA);
                btnSeguir.setForeground(Color.WHITE);
                btnSeguir.addActionListener(e -> {
                    confirmada = false;
                    dispose();
                });
                panelSur.add(btnSeguir);
            }

            JButton btnConfirmar = new JButton("Confirmar Retirada y Volver al Menú");
            btnConfirmar.setFont(new Font("Arial", Font.BOLD, 14));
            btnConfirmar.setBackground(COLOR_DORADO);
            btnConfirmar.setForeground(COLOR_FONDO);
            btnConfirmar.addActionListener(e -> {
                confirmada = true;
                JOptionPane.showMessageDialog(this, "Gracias por jugar a NBA Career Simulator.");
                dispose();
            });
            panelSur.add(btnConfirmar);
        }

        add(panelSur, BorderLayout.SOUTH);
    }

    //Comprobar si la retirada fue confirmada
    public boolean isConfirmada() {
        return confirmada;
    }
}