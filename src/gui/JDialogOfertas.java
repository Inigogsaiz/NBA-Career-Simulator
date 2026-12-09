package gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import domain.Contrato;

public class JDialogOfertas extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static final Color COLOR_FONDO = new Color(18, 30, 48);
	private static final Color COLOR_TARJETA = new Color(26, 42, 65);
	private static final Color COLOR_DORADO = new Color(220, 170, 75);
	private transient Contrato ofertaAceptada;
	private String[] ofertaSeleccionadaArray;

	
	public JDialogOfertas(JFrame parent, List<Contrato> ofertas, boolean obligatorioElegir) {
        super(parent, "Ofertas de Contrato", true);
        setLayout(new BorderLayout(10, 10));
        setSize(640, 430);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);
        if (obligatorioElegir) {
            setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        }

        JLabel lblTitulo = new JLabel("Equipos interesados (NBA y Europa)", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelOfertas = new JPanel(new GridLayout(0, 1, 10, 10));
        panelOfertas.setBackground(COLOR_FONDO);
        panelOfertas.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        for (Contrato contrato : ofertas) {
            JPanel panelPropuesta = new JPanel(new BorderLayout(10, 0));
            panelPropuesta.setBackground(COLOR_TARJETA);
            panelPropuesta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_DORADO),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));

            String info = String.format(
                    "<html><span style='color:#DCAA4B;font-size:13px;'><b>%s</b> (%s)</span><br>"
                    + "<span style='color:#FFFFFF;'>Salario: %s | Duración: %s | Rol: %s</span></html>",
                    contrato.getEquipo(), contrato.getLiga(),
                    contrato.getSalarioFormateado(), contrato.getDuracionFormateada(), contrato.getRol());
            JLabel lblInfo = new JLabel(info);

            JButton btnAceptar = new JButton("Aceptar Oferta");
            btnAceptar.setFont(new Font("Arial", Font.BOLD, 13));
            btnAceptar.setBackground(COLOR_DORADO);
            btnAceptar.setForeground(COLOR_FONDO);
            btnAceptar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            btnAceptar.addActionListener(e -> {
                ofertaAceptada = contrato;
                JOptionPane.showMessageDialog(this, "Has firmado con: " + contrato.getEquipo() + " (" + contrato.getLiga() + ")");
                dispose();
            });

            panelPropuesta.add(lblInfo, BorderLayout.CENTER);
            panelPropuesta.add(btnAceptar, BorderLayout.EAST);
            panelOfertas.add(panelPropuesta);
        }

        JScrollPane scrollPane = new JScrollPane(panelOfertas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_FONDO);
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(COLOR_FONDO);
        if (!obligatorioElegir) {
            JButton btnRechazarTodas = new JButton("Rechazar todas las ofertas");
            btnRechazarTodas.setFont(new Font("Arial", Font.BOLD, 13));
            btnRechazarTodas.setBackground(COLOR_TARJETA);
            btnRechazarTodas.setForeground(Color.WHITE);
            btnRechazarTodas.addActionListener(e -> dispose());
            panelSur.add(btnRechazarTodas);
        } else {
            JLabel lblAviso = new JLabel("Tu contrato anterior ha finalizado. Debes elegir un equipo para continuar.");
            lblAviso.setForeground(Color.LIGHT_GRAY);
            lblAviso.setFont(new Font("Arial", Font.PLAIN, 12));
            panelSur.add(lblAviso);
        }
        add(panelSur, BorderLayout.SOUTH);
    }

	public JDialogOfertas(JFrame parent, String[][] ofertas) {
        super(parent, "Ofertas de Contrato", true);
        setLayout(new BorderLayout(10, 10));
        setSize(600, 400);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Equipos interesados", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelOfertas = new JPanel(new GridLayout(0, 1, 10, 10));
        panelOfertas.setBackground(COLOR_FONDO);
        panelOfertas.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Generar paneles por cada oferta
        for (String[] oferta : ofertas) {
            JPanel panelPropuesta = new JPanel(new BorderLayout());
            panelPropuesta.setBackground(COLOR_TARJETA);
            panelPropuesta.setBorder(BorderFactory.createLineBorder(COLOR_DORADO));
            panelPropuesta.setBorder(BorderFactory.createEtchedBorder());

            String info = String.format("<html><b>%s</b><br>Salario: %s | Duración: %s | Rol: %s</html>",
                    oferta[0], oferta[1], oferta[2], oferta[3]);
            JLabel lblInfo = new JLabel(info);
            lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton btnAceptar = new JButton("Aceptar Oferta");
            btnAceptar.setFont(new Font("Arial", Font.BOLD, 13));
            btnAceptar.setBackground(COLOR_DORADO);
            btnAceptar.setForeground(COLOR_FONDO);
            btnAceptar.addActionListener(e -> {
                ofertaSeleccionadaArray = oferta;
                JOptionPane.showMessageDialog(this, "Has firmado con: " + oferta[0]);
                dispose();
            });

            panelPropuesta.add(lblInfo, BorderLayout.CENTER);
            panelPropuesta.add(btnAceptar, BorderLayout.EAST);
            panelOfertas.add(panelPropuesta);
        }

        JScrollPane scrollPane = new JScrollPane(panelOfertas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JButton btnRechazarTodas = new JButton("Rechazar todas las ofertas");
        btnRechazarTodas.setBackground(COLOR_TARJETA);
        btnRechazarTodas.setForeground(Color.WHITE);
        btnRechazarTodas.addActionListener(e -> dispose());
        JPanel panelSur = new JPanel();
        panelSur.setBackground(COLOR_FONDO);
        panelSur.add(btnRechazarTodas);
        add(panelSur, BorderLayout.SOUTH);
    }
	
	public Contrato getOfertaAceptada() {
		return ofertaAceptada;
	}

	public String[] getOfertaSeleccionadaArray() {
		return ofertaSeleccionadaArray;
	}
}