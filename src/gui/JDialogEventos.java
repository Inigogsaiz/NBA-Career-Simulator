package gui;

import javax.swing.*;
import java.awt.*;

public class JDialogEventos extends JDialog {
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ButtonGroup grupoOpciones;
    private String decisionTomada;

    public JDialogEventos(JFrame parent, String titulo, String descripcion, String[] opciones) {
        super(parent, "Evento de Carrera", true);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 350);
        setLocationRelativeTo(parent);

        //Panel de Informacion
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea txtDescripcion = new JTextArea(descripcion);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setOpaque(false);
        txtDescripcion.setEditable(false);
        txtDescripcion.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panelInfo.add(lblTitulo);
        panelInfo.add(txtDescripcion);

        //Panel de Opciones
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setBorder(BorderFactory.createTitledBorder("¿Qué quieres hacer?"));
        
        grupoOpciones = new ButtonGroup();
        for (String opcion : opciones) {
            JRadioButton radioBtn = new JRadioButton(opcion);
            grupoOpciones.add(radioBtn);
            panelOpciones.add(radioBtn);
            if (grupoOpciones.getSelection() == null) {
                radioBtn.setSelected(true);
            }
        }

        //Boton de Confirmar
        JButton btnConfirmar = new JButton("Confirmar decisión");
        btnConfirmar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConfirmar.addActionListener(e -> {
            // Guardar la opción seleccionada
            for (Component c : panelOpciones.getComponents()) {
                if (c instanceof JRadioButton) {
                    JRadioButton rb = (JRadioButton) c;
                    if (rb.isSelected()) {
                        decisionTomada = rb.getText();
                        break;
                    }
                }
            }
            dispose();
        });

        //Contenedor sur para y boton
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(panelOpciones, BorderLayout.CENTER);
        panelSur.add(btnConfirmar, BorderLayout.SOUTH);
        panelSur.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        add(panelInfo, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);
    }

    public String getDecisionTomada() {
        return decisionTomada;
    }
}