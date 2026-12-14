


package gui;

import java.awt.*;
import javax.swing.*;
import db.CreacionDAO;

public class JDialogDraft extends JDialog {

    private static final long serialVersionUID = 1L;

    private String nombreJugador;
    private Runnable alFinalizar;

    public JDialogDraft(JFrame ventanaPadre,
                        CreacionDAO dao, CreacionDAO.Perfil perfil,
                        Runnable alFinalizar) {

        super(ventanaPadre, "NBA Draft", true);

        String nombreJugador = perfil.nombre();
        this.nombreJugador = nombreJugador;
        this.alFinalizar = alFinalizar;

        setSize(600, 400);
        setLocationRelativeTo(ventanaPadre);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel lblTitulo = new JLabel(
            "NBA DRAFT",
            SwingConstants.CENTER
        );
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JTextArea txtDraft = new JTextArea();
        txtDraft.setEditable(false);
        txtDraft.setFont(new Font("Arial", Font.PLAIN, 17));
        txtDraft.setText(
            "Bienvenido al NBA Draft.\n\n"
            + "Jugador: " + nombreJugador + "\n\n"
            + "Los equipos están preparando sus elecciones...\n\n"
            + "Pulsa el botón para conocer el resultado."
        );

        panelPrincipal.add(txtDraft, BorderLayout.CENTER);

        JButton btnRevelar = new JButton("Revelar selección");

        btnRevelar.addActionListener(e -> {
            try { dao.guardarDraft(perfil.id(), 12, "Oklahoma City Thunder"); }
            catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar Draft", JOptionPane.ERROR_MESSAGE);
                return;
            }
            setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            txtDraft.setText(
                "NBA DRAFT - RESULTADO\n\n"
                + "Con el pick número 12...\n\n"
                + "OKLAHOMA CITY THUNDER selecciona a:\n\n"
                + nombreJugador.toUpperCase()
                + "\n\n¡Enhorabuena!"
            );

            btnRevelar.setText("Continuar");

            for (var listener : btnRevelar.getActionListeners()) {
                btnRevelar.removeActionListener(listener);
            }

            btnRevelar.addActionListener(evento -> {
                dispose();
                alFinalizar.run();
            });
        });

        panelPrincipal.add(btnRevelar, BorderLayout.SOUTH);
        EstiloCreacion.panel(panelPrincipal);
        setContentPane(panelPrincipal);
    }
}
