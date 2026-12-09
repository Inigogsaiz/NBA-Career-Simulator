package gui;

import javax.swing.*;
import java.awt.*;
import domain.Evento;


public class JDialogEventos extends JDialog {
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private ButtonGroup grupoOpciones;
    private String decisionTomada;
    private int indiceSeleccionado = -1;
    private boolean confirmado = false;
    private transient Evento evento;

    public JDialogEventos(JFrame parent, Evento evento) {
        this(parent, evento.getTitulo(), evento.getDescripcion(), evento.getOpciones());
        this.evento = evento;
    }

    public JDialogEventos(JFrame parent, String titulo, String descripcion, String[] opciones) {
        super(parent, "Evento de Carrera", true);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 350);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);

        //Panel de Informacion
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelInfo.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitulo.setForeground(COLOR_DORADO);

        JTextArea txtDescripcion = new JTextArea(descripcion);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setOpaque(false);
        txtDescripcion.setEditable(false);
        txtDescripcion.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        txtDescripcion.setFont(new Font("Arial", Font.PLAIN, 14));
        txtDescripcion.setForeground(Color.WHITE);

        panelInfo.add(lblTitulo);
        panelInfo.add(txtDescripcion);

        //Panel de Opciones
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setBackground(COLOR_TARJETA);
        panelOpciones.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_DORADO),
                "¿Qué quieres hacer?",
                0, 0,
                new Font("Arial", Font.BOLD, 13),
                COLOR_DORADO));
        
        grupoOpciones = new ButtonGroup();
        for (String opcion : opciones) {
            JRadioButton radioBtn = new JRadioButton(opcion);
            radioBtn.setOpaque(false);
            radioBtn.setForeground(Color.WHITE);
            radioBtn.setFont(new Font("Arial", Font.PLAIN, 13));
            grupoOpciones.add(radioBtn);
            panelOpciones.add(radioBtn);
            if (grupoOpciones.getSelection() == null) {
                radioBtn.setSelected(true);
            }
        }

        //Boton de Confirmar
        JButton btnConfirmar = new JButton("Confirmar decisión");
        btnConfirmar.setAlignmentX(Component.CENTER_ALIGNMENT);
        //Registro de decision
        btnConfirmar.setFont(new Font("Arial", Font.BOLD, 14));
        btnConfirmar.setBackground(COLOR_DORADO);
        btnConfirmar.setForeground(COLOR_FONDO);
        btnConfirmar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btnConfirmar.addActionListener(e -> {
            int indice = 0;
            for (Component c : panelOpciones.getComponents()) {
                if (c instanceof JRadioButton) {
                    JRadioButton rb = (JRadioButton) c;
                    if (rb.isSelected()) {
                        decisionTomada = rb.getText();
                        indiceSeleccionado = indice;
                        confirmado = true;
                        break;
                    }
                    indice++;
                }
            }
            if (evento != null && confirmado) {
                evento.setDecisionTomada(decisionTomada);
                double[] impactos = evento.getImpactosOvr();
                if (indiceSeleccionado >= 0 && indiceSeleccionado < impactos.length) {
                    evento.setImpactoOvrAplicado(impactos[indiceSeleccionado]);
                }
            }
            dispose();
        });

        //Contenedor sur para y boton
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.setBackground(COLOR_FONDO);
        panelSur.add(panelOpciones, BorderLayout.CENTER);
        panelSur.add(btnConfirmar, BorderLayout.SOUTH);
        panelSur.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        add(panelInfo, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);
    }

    public String getDecisionTomada() {
        return decisionTomada;
    }
    
    public int getIndiceSeleccionado() {
        return indiceSeleccionado;
    }

    public boolean isConfirmado() {
        return confirmado;
    }
}