

package gui;

import java.awt.*;
import javax.swing.*;
import db.CreacionDAO;

public class JFrameCrearJugador extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField txtNombre;
    private JComboBox<String> cbNacionalidad;
    private JComboBox<String> cbPosicion;
    private JSpinner spDorsal;
    private JComboBox<String> cbEstilo;
    private JRadioButton rbEEUU;
    private JRadioButton rbEuropa;
    private JPanel panelPrincipal;

    public JFrameCrearJugador() {

        setTitle("NBA Career Simulator - Crear jugador");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );
        setContentPane(panelPrincipal);

        // TITULO
        JLabel lblTitulo = new JLabel("CREAR JUGADOR");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 26));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // FORMULARIO
        JPanel panelFormulario = new JPanel(new GridLayout(0, 2, 15, 15));

        txtNombre = new JTextField();

        cbNacionalidad = new JComboBox<>(new String[] {
            "España", "Estados Unidos", "Francia",
            "Alemania", "Canadá", "Serbia", "Otra"
        });

        cbPosicion = new JComboBox<>(new String[] {
            "Base (PG)", "Escolta (SG)", "Alero (SF)",
            "Ala-pívot (PF)", "Pívot (C)"
        });

        spDorsal = new JSpinner(
            new SpinnerNumberModel(7, 0, 99, 1)
        );

        cbEstilo = new JComboBox<>(new String[] {
            "Anotador", "Organizador", "Defensor", "Equilibrado"
        });

        panelFormulario.add(new JLabel("Nombre del jugador:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Nacionalidad:"));
        panelFormulario.add(cbNacionalidad);

        panelFormulario.add(new JLabel("Posición:"));
        panelFormulario.add(cbPosicion);

        panelFormulario.add(new JLabel("Dorsal:"));
        panelFormulario.add(spDorsal);

        panelFormulario.add(new JLabel("Estilo de juego:"));
        panelFormulario.add(cbEstilo);

        // CAMINO DE FORMACION
        rbEEUU = new JRadioButton("Estados Unidos", true);
        rbEuropa = new JRadioButton("Europa");

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbEEUU);
        grupo.add(rbEuropa);

        JPanel panelCamino = new JPanel(new GridBagLayout());
        panelCamino.add(rbEEUU);
        panelCamino.add(rbEuropa);

        panelFormulario.add(new JLabel("Camino de formación:"));
        panelFormulario.add(panelCamino);

        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);

        // BOTONES
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnVolver = new JButton("Volver");
        JButton btnCrear = new JButton("Crear jugador");

        btnVolver.addActionListener(e -> dispose());

        btnCrear.addActionListener(e -> crearJugador());

        panelBotones.add(btnVolver);
        panelBotones.add(btnCrear);

        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        JButton recuperar = new JButton("Recuperar formación");
        panelBotones.add(recuperar);
        recuperar.addActionListener(e -> {
            try {
                CreacionDAO dao = new CreacionDAO();
                var perfil = dao.pendiente();
                if (perfil == null) JOptionPane.showMessageDialog(this, "No hay formación pendiente.");
                else mostrarFormacion(dao, perfil);
            } catch (Exception ex) { mostrarError(ex); }
        });
        EstiloCreacion.panel(panelPrincipal);
    }

    private void crearJugador() {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Debes introducir un nombre.",
                "Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nacionalidad =
            (String) cbNacionalidad.getSelectedItem();

        String posicion =
            (String) cbPosicion.getSelectedItem();

        int dorsal = (Integer) spDorsal.getValue();

        String estilo =
            (String) cbEstilo.getSelectedItem();

        String camino = rbEEUU.isSelected()
            ? "Estados Unidos" : "Europa";


        try {
            CreacionDAO dao = new CreacionDAO();
            int id = dao.crear(nombre, nacionalidad, posicion, dorsal, estilo, camino);
            mostrarFormacion(dao, dao.obtener(id));
        } catch (Exception ex) { mostrarError(ex); }
    }

    private void mostrarFormacion(CreacionDAO dao, CreacionDAO.Perfil perfil) throws java.sql.SQLException {
        if (perfil.pick() != null) { mostrarResultado(dao, perfil); return; }
        JPanelFormacion formacion = new JPanelFormacion(dao, perfil, () -> {
            JDialogDraft dialogo = new JDialogDraft(this, dao, perfil, () -> {
                try { mostrarResultado(dao, dao.obtener(perfil.id())); }
                catch (Exception ex) { mostrarError(ex); }
            });
            dialogo.setVisible(true);
        });
        cambiarPanel(formacion);
    }
    private void mostrarResultado(CreacionDAO dao, CreacionDAO.Perfil perfil) {
        cambiarPanel(new JPanelResultadoDraft(dao, perfil));
    }
    private void cambiarPanel(JPanel panel) {
        panelPrincipal.removeAll();
        panelPrincipal.add(panel, BorderLayout.CENTER);
        panelPrincipal.revalidate();
        panelPrincipal.repaint();
    }
    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de persistencia", JOptionPane.ERROR_MESSAGE);
    }
}

