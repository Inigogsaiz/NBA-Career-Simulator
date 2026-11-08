package gui;

import javax.swing.*;
import java.awt.*;

public class JDialogOfertas extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public JDialogOfertas(JFrame parent, String[][] ofertas) {
        super(parent, "Ofertas de Contrato", true);
        setLayout(new BorderLayout(10, 10));
        setSize(600, 400);
        setLocationRelativeTo(parent);

        JLabel lblTitulo = new JLabel("Equipos interesados", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelOfertas = new JPanel(new GridLayout(0, 1, 10, 10));
        panelOfertas.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Generar paneles por cada oferta
        for (String[] oferta : ofertas) {
            JPanel panelPropuesta = new JPanel(new BorderLayout());
            panelPropuesta.setBorder(BorderFactory.createEtchedBorder());

            String info = String.format("<html><b>%s</b><br>Salario: %s | Duración: %s | Rol: %s</html>",
                    oferta[0], oferta[1], oferta[2], oferta[3]);
            JLabel lblInfo = new JLabel(info);
            lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton btnAceptar = new JButton("Aceptar Oferta");
            btnAceptar.addActionListener(e -> {
                JOptionPane.showMessageDialog(this, "Has firmado con: " + oferta[0]);
                dispose();
            });

            panelPropuesta.add(lblInfo, BorderLayout.CENTER);
            panelPropuesta.add(btnAceptar, BorderLayout.EAST);
            panelOfertas.add(panelPropuesta);
        }

        JScrollPane scrollPane = new JScrollPane(panelOfertas);
        add(scrollPane, BorderLayout.CENTER);

        JButton btnRechazarTodas = new JButton("Rechazar todas las ofertas");
        btnRechazarTodas.addActionListener(e -> dispose());
        JPanel panelSur = new JPanel();
        panelSur.add(btnRechazarTodas);
        add(panelSur, BorderLayout.SOUTH);
    }
}