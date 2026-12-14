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
            // Migración de partidas existentes y sincronización automática.
            s.executeUpdate("CREATE TABLE IF NOT EXISTS AtributosCreacion (id_creacion INTEGER PRIMARY KEY REFERENCES Creacion(id) ON DELETE CASCADE,tiro INTEGER NOT NULL CHECK(tiro BETWEEN 0 AND 99),finalizacion INTEGER NOT NULL CHECK(finalizacion BETWEEN 0 AND 99),pase INTEGER NOT NULL CHECK(pase BETWEEN 0 AND 99),defensa INTEGER NOT NULL CHECK(defensa BETWEEN 0 AND 99),rebote INTEGER NOT NULL CHECK(rebote BETWEEN 0 AND 99),fisico INTEGER NOT NULL CHECK(fisico BETWEEN 0 AND 99))");
            String actualizar = "INSERT OR REPLACE INTO AtributosCreacion(id_creacion,tiro,finalizacion,pase,defensa,rebote,fisico) SELECT c.id,MIN(99,65 + CASE WHEN c.estilo='Anotador' THEN 8 ELSE 0 END + 5*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar tiro')),MIN(99,65 + CASE WHEN c.estilo='Anotador' THEN 5 ELSE 0 END + 3*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar tiro')),MIN(99,65 + CASE WHEN c.estilo='Organizador' THEN 10 ELSE 0 END + 5*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar visión de juego')),MIN(99,65 + CASE WHEN c.estilo='Defensor' THEN 8 ELSE 0 END + 5*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar defensa')),MIN(99,65 + CASE WHEN c.estilo='Defensor' THEN 5 ELSE 0 END + 3*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar defensa') + 3*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar físico')),MIN(99,65 + CASE WHEN c.estilo='' THEN 0 ELSE 0 END + 5*(SELECT COUNT(*) FROM Formacion f WHERE f.id_creacion=c.id AND f.decision='Mejorar físico')) FROM Creacion c";
            s.executeUpdate("CREATE TRIGGER IF NOT EXISTS atributos_crear AFTER INSERT ON Creacion BEGIN " + actualizar + " WHERE c.id=NEW.id; END");
            s.executeUpdate("CREATE TRIGGER IF NOT EXISTS atributos_entrenar AFTER INSERT ON Formacion BEGIN " + actualizar + " WHERE c.id=NEW.id_creacion; END");
            s.executeUpdate("CREATE TRIGGER IF NOT EXISTS atributos_retroceder AFTER DELETE ON Formacion BEGIN " + actualizar + " WHERE c.id=OLD.id_creacion; END");
            s.executeUpdate("CREATE TRIGGER IF NOT EXISTS atributos_editar AFTER UPDATE ON Formacion BEGIN " + actualizar + " WHERE c.id=NEW.id_creacion; END");
            s.executeUpdate(actualizar);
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
        try (Connection c = db.abrirConexion(); PreparedStatement s = c.prepareStatement("SELECT * FROM AtributosCreacion WHERE id_creacion=?")) {
            s.setInt(1,id);
            try (ResultSet r=s.executeQuery()) {
                if (!r.next()) throw new SQLException("Jugador inexistente");
                return leerAtributos(r);
            }
        }
    }
    private static Atributos leerAtributos(ResultSet r) throws SQLException {
        return new Atributos(r.getInt("tiro"),r.getInt("finalizacion"),r.getInt("pase"),r.getInt("defensa"),r.getInt("rebote"),r.getInt("fisico"));
    }
    public Atributos atributosPartida(int idPartida) throws SQLException {
        try (Connection c=db.abrirConexion(); PreparedStatement s=c.prepareStatement("SELECT a.* FROM AtributosCreacion a JOIN Creacion cr ON cr.id=a.id_creacion WHERE cr.id_partida=?")) {
            s.setInt(1,idPartida);
            try (ResultSet r=s.executeQuery()) { return r.next()?leerAtributos(r):null; }
        }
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
