package db;

import java.sql.*;
import java.util.*;
import domain.*;

// Persistencia de la etapa previa a la carrera profesional.
public class CreacionDAO {
    private final GestorDB db;
    public record Perfil(int id, String nombre, String nacionalidad, String posicion,
                         int dorsal, String estilo, String camino, Integer pick, String equipo) {}
    public record Atributos(int tiro,int finalizacion,int pase,int defensa,int rebote,int fisico) {
        public int ovr() { return Math.round((tiro+finalizacion+pase+defensa+rebote+fisico)/6f); }
    }
    public record Entrenamiento(int edad, String decision) {}

    public CreacionDAO() throws java.io.IOException, ClassNotFoundException, SQLException {
        db = new GestorDB();
        db.crearBBDD();
        try (Connection c = db.abrirConexion(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS Creacion (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, nacionalidad TEXT NOT NULL, posicion TEXT NOT NULL, dorsal INTEGER NOT NULL CHECK(dorsal BETWEEN 0 AND 99), estilo TEXT NOT NULL, camino TEXT NOT NULL, pick INTEGER, equipo TEXT, id_partida INTEGER UNIQUE REFERENCES Partida(id) ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS Formacion (id_creacion INTEGER NOT NULL REFERENCES Creacion(id) ON DELETE CASCADE, edad INTEGER NOT NULL CHECK(edad BETWEEN 16 AND 19), decision TEXT NOT NULL, PRIMARY KEY(id_creacion, edad))");
        }
    }

    public int crear(String nombre, String nacionalidad, String posicion, int dorsal,
                     String estilo, String camino) throws SQLException {
        String sql = "INSERT INTO Creacion(nombre,nacionalidad,posicion,dorsal,estilo,camino) VALUES(?,?,?,?,?,?)";
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1,nombre); s.setString(2,nacionalidad); s.setString(3,posicion);
            s.setInt(4,dorsal); s.setString(5,estilo); s.setString(6,camino);
            s.executeUpdate();
            try (ResultSet r = s.getGeneratedKeys()) {
                if (r.next()) return r.getInt(1);
                throw new SQLException("No se obtuvo el ID de creación");
            }
        }
    }

    private Perfil leer(ResultSet r) throws SQLException {
        return new Perfil(r.getInt("id"),r.getString("nombre"),r.getString("nacionalidad"),
            r.getString("posicion"),r.getInt("dorsal"),r.getString("estilo"),r.getString("camino"),
            (Integer) r.getObject("pick"),r.getString("equipo"));
    }
    public Perfil pendiente() throws SQLException {
        try (Connection c = db.abrirConexion(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM Creacion WHERE id_partida IS NULL ORDER BY id DESC LIMIT 1")) {
            return r.next() ? leer(r) : null;
        }
    }
    public Perfil obtener(int id) throws SQLException {
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("SELECT * FROM Creacion WHERE id=?")) {
            s.setInt(1,id);
            try (ResultSet r = s.executeQuery()) { return r.next() ? leer(r) : null; }
        }
    }
    public List<Entrenamiento> historial(int id) throws SQLException {
        List<Entrenamiento> lista = new ArrayList<>();
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("SELECT edad,decision FROM Formacion WHERE id_creacion=? ORDER BY edad")) {
            s.setInt(1,id);
            try (ResultSet r = s.executeQuery()) {
                while(r.next()) lista.add(new Entrenamiento(r.getInt(1),r.getString(2)));
            }
        }
        return lista;
    }
    public void guardarAnio(int id, int edad, String decision) throws SQLException {
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("INSERT INTO Formacion SELECT ?,?,? WHERE EXISTS (SELECT 1 FROM Creacion WHERE id=? AND pick IS NULL AND id_partida IS NULL) AND ?=16+(SELECT COUNT(*) FROM Formacion WHERE id_creacion=?)")) {
            s.setInt(1,id); s.setInt(2,edad); s.setString(3,decision); s.setInt(4,id); s.setInt(5,edad); s.setInt(6,id);
            if(s.executeUpdate()!=1) throw new SQLException("Año de formación no válido");
        }
    }
    public void retroceder(int id, int edad) throws SQLException {
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("DELETE FROM Formacion WHERE id_creacion=? AND edad=? AND edad=(SELECT MAX(edad) FROM Formacion WHERE id_creacion=?) AND EXISTS (SELECT 1 FROM Creacion WHERE id=? AND pick IS NULL AND id_partida IS NULL)")) {
            s.setInt(1,id); s.setInt(2,edad); s.setInt(3,id); s.setInt(4,id);
            if(s.executeUpdate()!=1) throw new SQLException("No se puede retroceder");
        }
    }
    public void guardarDraft(int id, int pick, String equipo) throws SQLException {
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("UPDATE Creacion SET pick=?,equipo=? WHERE id=? AND pick IS NULL AND id_partida IS NULL AND (SELECT COUNT(*) FROM Formacion WHERE id_creacion=?)=4")) {
            s.setInt(1,pick); s.setString(2,equipo); s.setInt(3,id); s.setInt(4,id);
            if(s.executeUpdate()!=1) throw new SQLException("Draft no disponible");
        }
    }
    public Atributos atributos(int id) throws SQLException {
        Perfil p = obtener(id);
        if(p == null) throw new SQLException("Jugador inexistente");
        int[] a = {65,65,65,65,65,65};
        switch(p.estilo()) {
            case "Anotador": a[0]+=8; a[1]+=5; break;
            case "Organizador": a[2]+=10; break;
            case "Defensor": a[3]+=8; a[4]+=5; break;
        }
        for(Entrenamiento e : historial(id)) {
            switch(e.decision()) {
                case "Mejorar tiro": a[0]+=5; a[1]+=3; break;
                case "Mejorar físico": a[5]+=5; a[4]+=3; break;
                case "Mejorar defensa": a[3]+=5; a[4]+=3; break;
                case "Mejorar visión de juego": a[2]+=5; break;
            }
        }
        for(int j=0;j<a.length;j++) a[j]=Math.min(99,a[j]);
        return new Atributos(a[0],a[1],a[2],a[3],a[4],a[5]);
    }
    public Partida iniciarCarrera(int id) throws SQLException {
        Perfil p = obtener(id);
        if(p==null || p.pick()==null) throw new SQLException("Falta completar el Draft");
        SimuladorCarrera sim = new SimuladorCarrera();
        int ovr = atributos(id).ovr();
        int potencial = sim.calcularPotencial(ovr), mejora = sim.calcularEdadInicioMejora(19);
        try(Connection c = db.abrirConexion()) {
            c.setAutoCommit(false);
            try {
                int partida;
                try(PreparedStatement s=c.prepareStatement("INSERT INTO Partida(nombre_jugador,equipo_actual,edad_actual,ovr_actual,potencial,edad_inicio_mejora,estancado) VALUES(?,?,19,?,?,?,0)", Statement.RETURN_GENERATED_KEYS)) {
                    s.setString(1,p.nombre()); s.setString(2,p.equipo()); s.setInt(3,ovr); s.setInt(4,potencial); s.setInt(5,mejora); s.executeUpdate();
                    try(ResultSet r=s.getGeneratedKeys()) { if(!r.next()) throw new SQLException("Sin ID de partida"); partida=r.getInt(1); }
                }
                try(PreparedStatement s=c.prepareStatement("UPDATE Creacion SET id_partida=? WHERE id=? AND id_partida IS NULL")) {
                    s.setInt(1,partida); s.setInt(2,id); if(s.executeUpdate()!=1) throw new SQLException("Carrera ya iniciada");
                }
                Contrato contrato=Contrato.crearContratoRookie(partida,p.equipo(),2026);
                try(PreparedStatement s=c.prepareStatement("INSERT INTO Contrato(id_partida,equipo,liga,salario_anual,duracion_anios,anios_restantes,rol,temporada_inicio,activo) VALUES(?,?,?,?,?,?,?,?,?)")) {
                    s.setInt(1,partida); s.setString(2,contrato.getEquipo()); s.setString(3,contrato.getLiga()); s.setDouble(4,contrato.getSalarioAnual()); s.setInt(5,contrato.getDuracionAnios()); s.setInt(6,contrato.getAniosRestantes()); s.setString(7,contrato.getRol()); s.setInt(8,contrato.getTemporadaInicio()); s.setBoolean(9,true); s.executeUpdate();
                }
                c.commit();
                return new Partida(partida,p.nombre(),p.equipo(),19,ovr,potencial,mejora,false);
            } catch(SQLException e) { c.rollback(); throw e; }
        }
    }
    public GestorDB getGestor() { return db; }
}

