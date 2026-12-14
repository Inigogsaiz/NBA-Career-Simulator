

package gui;

import java.awt.*;
import java.sql.SQLException;

import javax.swing.*;
import db.CreacionDAO;

public class JPanelResultadoDraft extends JPanel {

    private static final long serialVersionUID = 1L;

    public JPanelResultadoDraft(CreacionDAO dao, CreacionDAO.Perfil perfil) {
        String nombreJugador = perfil.nombre();

        setLayout(new BorderLayout(20, 20));
        setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel lblTitulo = new JLabel(
            "RESULTADO DEL DRAFT",
            SwingConstants.CENTER
        );

        lblTitulo.setFont(new Font("Arial", Font.BOLD, 26));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelDatos = new JPanel(new GridLayout(0, 1, 12, 12));

        panelDatos.add(new JLabel("Jugador: " + nombreJugador));
        panelDatos.add(new JLabel("Pick: " + perfil.pick()));
        panelDatos.add(new JLabel("Equipo: " + perfil.equipo()));
        panelDatos.add(new JLabel("Estado: Seleccionado en el Draft"));
        panelDatos.add(new JLabel("Contrato rookie: 3 años"));

        add(panelDatos, BorderLayout.CENTER);

        JButton btnContinuar = new JButton("Comenzar carrera");

		btnContinuar.addActionListener(e -> {
			JFrame ventanaCreacion = (JFrame) SwingUtilities.getWindowAncestor(this);

			JDialogCarga dialogoCarga = new JDialogCarga(ventanaCreacion);
			dialogoCarga.setVisible(true);

			if (!dialogoCarga.isCargaAceptada()) {
				return;
			}
			
			try {
				JFrameCarrera ventanaCarrera = new JFrameCarrera(dao.getGestor(), dao.iniciarCarrera(perfil.id()), java.util.Collections.emptyList());
				ventanaCarrera.setVisible(true);

				if (ventanaCreacion != null) {
					ventanaCreacion.dispose();
				}
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this,
						"No se ha podido crear la partida: " + ex.getMessage(),
						"Error al iniciar la carrera", JOptionPane.ERROR_MESSAGE);
			}
		});

        add(btnContinuar, BorderLayout.SOUTH);
        EstiloCreacion.panel(this);
    }
}
