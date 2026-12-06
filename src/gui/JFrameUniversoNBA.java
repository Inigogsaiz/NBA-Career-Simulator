package gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import domain.Equipo;
import domain.Jugador;
import domain.Premio;
import domain.SeriePlayoff;

public class JFrameUniversoNBA extends JFrame {
    private static final long serialVersionUID = 1L;

    // Datos de ejemplo (más adelante vendrán de la BD)
    private List<Equipo> equipos = new ArrayList<>();
    private List<Jugador> jugadores = new ArrayList<>();
    private List<SeriePlayoff> series = new ArrayList<>();
    private List<Premio> premios = new ArrayList<>();

    public JFrameUniversoNBA() {
        setTitle("Universo NBA");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        inicializarDatos();

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Clasificación", new JScrollPane(crearTablaClasificacion()));
        pestanas.addTab("Jugadores", new JScrollPane(crearTablaJugadores()));
        pestanas.addTab("Playoffs", new JScrollPane(crearTablaPlayoffs()));
        pestanas.addTab("Premios", new JScrollPane(crearTablaPremios()));
        add(pestanas);
    }

    private void inicializarDatos() {
        equipos.add(new Equipo("Boston Celtics", "Este", 61, 21));
        equipos.add(new Equipo("Cleveland Cavaliers", "Este", 58, 24));
        equipos.add(new Equipo("New York Knicks", "Este", 51, 31));
        equipos.add(new Equipo("Oklahoma City Thunder", "Oeste", 64, 18));
        equipos.add(new Equipo("Denver Nuggets", "Oeste", 55, 27));
        equipos.add(new Equipo("Los Angeles Lakers", "Oeste", 49, 33));

        jugadores.add(new Jugador("Nikola Jokic", "Denver Nuggets", "Pívot", 98));
        jugadores.add(new Jugador("Shai Gilgeous-Alexander", "Oklahoma City Thunder", "Base", 97));
        jugadores.add(new Jugador("Luka Doncic", "Los Angeles Lakers", "Base", 96));
        jugadores.add(new Jugador("Jayson Tatum", "Boston Celtics", "Alero", 95));
        jugadores.add(new Jugador("Jalen Brunson", "New York Knicks", "Base", 91));

        series.add(new SeriePlayoff("Final de conferencia Este", "Celtics", "Knicks", "4-2"));
        series.add(new SeriePlayoff("Final de conferencia Oeste", "Thunder", "Nuggets", "4-3"));
        series.add(new SeriePlayoff("Finales NBA", "Thunder", "Celtics", "4-2"));

        premios.add(new Premio("MVP", "Nikola Jokic"));
        premios.add(new Premio("Rookie del Año", "Cooper Flagg"));
        premios.add(new Premio("Campeón de la NBA", "Oklahoma City Thunder"));
    }

    private JTable crearTablaClasificacion() {
        String[] columnas = { "Equipo", "Conferencia", "Victorias", "Derrotas" };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (Equipo e : equipos) {
            modelo.addRow(new Object[] { e.getNombre(), e.getConferencia(), e.getVictorias(), e.getDerrotas() });
        }
        return crearTabla(modelo);
    }

    private JTable crearTablaJugadores() {
        String[] columnas = { "Nombre", "Equipo", "Posición", "OVR" };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (Jugador j : jugadores) {
            modelo.addRow(new Object[] { j.getNombre(), j.getEquipo(), j.getPosicion(), j.getOvr() });
        }
        return crearTabla(modelo);
    }

    private JTable crearTablaPlayoffs() {
        String[] columnas = { "Ronda", "Equipo A", "Equipo B", "Resultado" };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (SeriePlayoff s : series) {
            modelo.addRow(new Object[] { s.getRonda(), s.getEquipoA(), s.getEquipoB(), s.getResultado() });
        }
        return crearTabla(modelo);
    }

    private JTable crearTablaPremios() {
        String[] columnas = { "Premio", "Ganador" };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (Premio p : premios) {
            modelo.addRow(new Object[] { p.getNombre(), p.getGanador() });
        }
        return crearTabla(modelo);
    }

    // Tabla no editable
    private JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setDefaultEditor(Object.class, null);
        return tabla;
    }

    // Solo para probar la ventana
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new JFrameUniversoNBA().setVisible(true));
    }
}
