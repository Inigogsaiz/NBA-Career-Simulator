

package gui;

import java.awt.*;
import javax.swing.*;
import db.CreacionDAO;
import java.sql.SQLException;

public class JPanelFormacion extends JPanel {

    private static final long serialVersionUID = 1L;

    private int edad = 16;
    private final CreacionDAO dao;
    private final int id;
    private String nombreJugador;
    private String camino;
    private Runnable alTerminar;

    private JLabel lblEdad;
    private JProgressBar barraProgreso;
    private JComboBox<String> cbEntrenamiento;
    private JTextArea txtHistorial;
    private JButton btnAvanzar;
    private JButton btnAnterior;

    public JPanelFormacion(CreacionDAO dao, CreacionDAO.Perfil perfil,
                           Runnable alTerminar) throws SQLException {
        this.dao = dao;
        this.id = perfil.id();
        String nombreJugador = perfil.nombre();
        String camino = perfil.camino();

        this.nombreJugador = nombreJugador;
        this.camino = camino;
        this.alTerminar = alTerminar;

        setLayout(new BorderLayout(15, 15));
        setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // TITULO
        JLabel lblTitulo = new JLabel("FORMACIÓN DEL JUGADOR");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 25));
        add(lblTitulo, BorderLayout.NORTH);

        // PANEL CENTRAL
        JPanel panelCentral = new JPanel(new BorderLayout(15, 15));

        JPanel panelDatos = new JPanel(new GridLayout(0, 1, 10, 10));

        panelDatos.add(new JLabel("Jugador: " + nombreJugador));
        panelDatos.add(new JLabel("Camino elegido: " + camino));

        lblEdad = new JLabel("Edad actual: 16 años");
        panelDatos.add(lblEdad);

        barraProgreso = new JProgressBar(0, 4);
        barraProgreso.setStringPainted(true);
        panelDatos.add(barraProgreso);

        panelDatos.add(new JLabel("Selecciona tu entrenamiento:"));

        cbEntrenamiento = new JComboBox<>(new String[] {
            "Mejorar tiro",
            "Mejorar físico",
            "Mejorar defensa",
            "Mejorar visión de juego"
        });

        panelDatos.add(cbEntrenamiento);

        panelCentral.add(panelDatos, BorderLayout.NORTH);

        // HISTORIAL
        txtHistorial = new JTextArea();
        txtHistorial.setEditable(false);
        txtHistorial.setFont(new Font("Arial", Font.PLAIN, 15));

        JScrollPane scroll = new JScrollPane(txtHistorial);
        scroll.setBorder(
            BorderFactory.createTitledBorder("Historial de formación")
        );

        panelCentral.add(scroll, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // BOTON
        btnAvanzar = new JButton("Completar año de formación");

        btnAvanzar.addActionListener(e -> avanzarAnio());

        JPanel panelBotones =
            new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnAnterior = new JButton("Anterior");
        btnAnterior.addActionListener(e -> retroceder());
        panelBotones.add(btnAnterior);
        panelBotones.add(btnAvanzar);
        add(panelBotones, BorderLayout.SOUTH);
        for (var entrada : dao.historial(id)) {
            txtHistorial.append("Edad " + entrada.edad() + ": " + entrada.decision() + " (" + camino + ")\n");
            edad++;
        }
        actualizarProgreso();
        EstiloCreacion.panel(this);
    }

    private void avanzarAnio() {

        String entrenamiento =
            (String) cbEntrenamiento.getSelectedItem();

        if (edad == 20) { alTerminar.run(); return; }
        try {
            dao.guardarAnio(id, edad, entrenamiento);
            txtHistorial.append("Edad " + edad + ": " + entrenamiento + " (" + camino + ")\n");
            edad++;
            actualizarProgreso();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void retroceder() {
        if (edad <= 16) return;
        try {
            var historial = dao.historial(id);
            String decision = historial.get(historial.size()-1).decision();
            dao.retroceder(id, edad-1);
            edad--;
            txtHistorial.setText("");
            for(var entrada : dao.historial(id))
                txtHistorial.append("Edad " + entrada.edad() + ": " + entrada.decision() + " (" + camino + ")\n");
            cbEntrenamiento.setSelectedItem(decision);
            actualizarProgreso();
        } catch(SQLException ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
    }
    private void actualizarProgreso() {
        barraProgreso.setValue(edad - 16);
        lblEdad.setText("Edad actual: " + Math.min(edad,19) + " años");
        btnAnterior.setEnabled(edad > 16);
        btnAvanzar.setText(edad == 20 ? "Ir al Draft" : "Completar año de formación");
        cbEntrenamiento.setEnabled(edad < 20);
    }
}

