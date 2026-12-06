package gui;

import javax.swing.*;
import java.awt.*;

public class JDialogRetirada extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public JDialogRetirada(JFrame parent, String tipoRetirada, String resumenCarrera, String estadisticas) {
        super(parent, "Retirada", true);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 450);
        setLocationRelativeTo(parent);

        JLabel lblTitulo = new JLabel("Fin de una era: " + tipoRetirada, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelDatos = new JPanel(new GridLayout(2, 1, 10, 10));
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        //Resumen de la carrera
        JPanel panelResumen = new JPanel(new BorderLayout());
        panelResumen.setBorder(BorderFactory.createTitledBorder("Resumen de la carrera"));
        JTextArea txtResumen = new JTextArea(resumenCarrera);
        txtResumen.setWrapStyleWord(true);
        txtResumen.setLineWrap(true);
        txtResumen.setEditable(false);
        panelResumen.add(new JScrollPane(txtResumen), BorderLayout.CENTER);

        //Estadisticas
        JPanel panelStats = new JPanel(new BorderLayout());
        panelStats.setBorder(BorderFactory.createTitledBorder("Principales Logros y Estadísticas"));
        JTextArea txtStats = new JTextArea(estadisticas);
        txtStats.setEditable(false);
        panelStats.add(new JScrollPane(txtStats), BorderLayout.CENTER);

        panelDatos.add(panelResumen);
        panelDatos.add(panelStats);
        add(panelDatos, BorderLayout.CENTER);

        JButton btnConfirmar = new JButton("Confirmar Retirada y Volver al Menú");
        btnConfirmar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Gracias por jugar a NBA Career Simulator.");
            dispose();
            
            if (parent != null) {
                parent.dispose(); 
            }
            
            JFramePrincipal menuPrincipal = new JFramePrincipal();
            menuPrincipal.setVisible(true);
        });

        JPanel panelSur = new JPanel();
        panelSur.add(btnConfirmar);
        add(panelSur, BorderLayout.SOUTH);
    }
}