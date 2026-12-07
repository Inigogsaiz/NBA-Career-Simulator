package db;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import domain.Partida;
import domain.Temporada;

public class GestorDB {

	private final String cadenaConexion;

	public GestorDB() throws IOException, ClassNotFoundException {
		Properties propiedades = new Properties();

		try (FileReader lector = new FileReader("conf/app.properties")) {
			propiedades.load(lector);
		}

		String driver = propiedades.getProperty("driver");
		String rutaBD = propiedades.getProperty("file");
		cadenaConexion = propiedades.getProperty("connection");

		if (driver == null || rutaBD == null || cadenaConexion == null) {
			throw new IOException("Falta driver, file o connection en conf/app.properties");
		}

		Class.forName(driver);

		File archivoBD = new File(rutaBD);
		File carpetaBD = archivoBD.getParentFile();

		if (carpetaBD != null && !carpetaBD.isDirectory() && !carpetaBD.mkdirs()) {
			throw new IOException("No se ha podido crear la carpeta: " + carpetaBD);
		}
	}

	public Connection abrirConexion() throws SQLException {
		Properties opciones = new Properties();
		opciones.setProperty("foreign_keys", "true");
		return DriverManager.getConnection(cadenaConexion, opciones);
	}
	
	public void crearBBDD() throws SQLException {
		String sqlPartida = "CREATE TABLE IF NOT EXISTS Partida ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "nombre_jugador TEXT NOT NULL, "
				+ "equipo_actual TEXT NOT NULL, "
				+ "edad_actual INTEGER NOT NULL, "
				+ "ovr_actual REAL NOT NULL, "
				+ "potencial INTEGER NOT NULL, "
				+ "edad_inicio_mejora INTEGER NOT NULL, "
				+ "estancado INTEGER NOT NULL)";

		String sqlTemporada = "CREATE TABLE IF NOT EXISTS Temporada ("
				+ "id_partida INTEGER NOT NULL, "
				+ "año_inicio INTEGER NOT NULL, "
				+ "equipo TEXT NOT NULL, "
				+ "edad_inicial INTEGER NOT NULL, "
				+ "ovr_inicial REAL NOT NULL, "
				+ "ovr_final REAL NOT NULL, "
				+ "partidos_jugados INTEGER NOT NULL, "
				+ "minutos_totales INTEGER NOT NULL, "
				+ "puntos_totales INTEGER NOT NULL, "
				+ "rebotes_totales INTEGER NOT NULL, "
				+ "asistencias_totales INTEGER NOT NULL, "
				+ "robos_totales INTEGER NOT NULL, "
				+ "tapones_totales INTEGER NOT NULL, "
				+ "PRIMARY KEY (id_partida, año_inicio), "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";

		try (Connection conexion = abrirConexion()) {
			try (PreparedStatement sentencia = conexion.prepareStatement(sqlPartida)) {
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(sqlTemporada)) {
				sentencia.executeUpdate();
			}
		}
	}
	
	public int insertarPartida(String nombreJugador, String equipoActual, int edadActual,
			double ovrActual, int potencial, int edadInicioMejora, boolean estancado) throws SQLException {

		String sql = "INSERT INTO Partida "
				+ "(nombre_jugador, equipo_actual, edad_actual, ovr_actual, potencial, edad_inicio_mejora, estancado) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

			sentencia.setString(1, nombreJugador);
			sentencia.setString(2, equipoActual);
			sentencia.setInt(3, edadActual);
			sentencia.setDouble(4, ovrActual);
			sentencia.setInt(5, potencial);
			sentencia.setInt(6, edadInicioMejora);
			sentencia.setBoolean(7, estancado);

			int filasInsertadas = sentencia.executeUpdate();
			if (filasInsertadas != 1) {
				throw new SQLException("No se ha podido crear la partida.");
			}

			try (ResultSet resultado = sentencia.getGeneratedKeys()) {
				if (resultado.next()) {
					return resultado.getInt(1);
				}

				throw new SQLException("No se ha podido obtener el identificador de la partida.");
			}
		}
	}
	
	// IAG (ChatGPT): Me ha ayudado a usar commit() para guardar juntos los cambios de la temporada
	// y la partida, y rollback() para deshacerlos si algo falla.
	
	public void guardarTemporada(int idPartida, Temporada temporada, boolean estancado) throws SQLException {
		String sqlTemporada = "INSERT INTO Temporada "
				+ "(id_partida, año_inicio, equipo, edad_inicial, ovr_inicial, ovr_final, "
				+ "partidos_jugados, minutos_totales, puntos_totales, rebotes_totales, "
				+ "asistencias_totales, robos_totales, tapones_totales) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		String sqlPartida = "UPDATE Partida SET edad_actual = ?, ovr_actual = ?, estancado = ? "
				+ "WHERE id = ? AND edad_actual = ?";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement insertar = conexion.prepareStatement(sqlTemporada);
					PreparedStatement actualizar = conexion.prepareStatement(sqlPartida)) {

				insertar.setInt(1, idPartida);
				insertar.setInt(2, temporada.getAñoInicio());
				insertar.setString(3, temporada.getEquipo());
				insertar.setInt(4, temporada.getEdadInicial());
				insertar.setDouble(5, temporada.getOvrInicial());
				insertar.setDouble(6, temporada.getOvrFinal());
				insertar.setInt(7, temporada.getPartidosJugados());
				insertar.setInt(8, temporada.getMinutosTotales());
				insertar.setInt(9, temporada.getPuntosTotales());
				insertar.setInt(10, temporada.getRebotesTotales());
				insertar.setInt(11, temporada.getAsistenciasTotales());
				insertar.setInt(12, temporada.getRobosTotales());
				insertar.setInt(13, temporada.getTaponesTotales());
				insertar.executeUpdate();

				actualizar.setInt(1, temporada.getEdadInicial() + 1);
				actualizar.setDouble(2, temporada.getOvrFinal());
				actualizar.setBoolean(3, estancado);
				actualizar.setInt(4, idPartida);
				actualizar.setInt(5, temporada.getEdadInicial());

				if (actualizar.executeUpdate() != 1) {
					throw new SQLException("La edad guardada en la partida no coincide con la temporada.");
				}

				conexion.commit();
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}
	
	public void borrarPartida(int idPartida) throws SQLException {
		String sqlTemporadas = "DELETE FROM Temporada WHERE id_partida = ?";
		String sqlPartida = "DELETE FROM Partida WHERE id = ?";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement borrarTemporadas = conexion.prepareStatement(sqlTemporadas);
					PreparedStatement borrarPartida = conexion.prepareStatement(sqlPartida)) {

				borrarTemporadas.setInt(1, idPartida);
				borrarTemporadas.executeUpdate();

				borrarPartida.setInt(1, idPartida);
				int filasBorradas = borrarPartida.executeUpdate();

				if (filasBorradas != 1) {
					throw new SQLException("No se ha encontrado la partida que quieres borrar.");
				}

				conexion.commit();
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}
	
	public List<Temporada> obtenerTemporadas(int idPartida) throws SQLException {
		List<Temporada> temporadas = new ArrayList<>();

		String sql = "SELECT año_inicio, equipo, edad_inicial, ovr_inicial, ovr_final, "
				+ "partidos_jugados, minutos_totales, puntos_totales, rebotes_totales, "
				+ "asistencias_totales, robos_totales, tapones_totales "
				+ "FROM Temporada WHERE id_partida = ? ORDER BY año_inicio";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet resultado = sentencia.executeQuery()) {
				while (resultado.next()) {
					Temporada temporada = new Temporada(
							resultado.getInt("año_inicio"),
							resultado.getString("equipo"),
							resultado.getInt("edad_inicial"),
							resultado.getDouble("ovr_inicial"),
							resultado.getDouble("ovr_final"),
							resultado.getInt("partidos_jugados"),
							resultado.getInt("minutos_totales"),
							resultado.getInt("puntos_totales"),
							resultado.getInt("rebotes_totales"),
							resultado.getInt("asistencias_totales"),
							resultado.getInt("robos_totales"),
							resultado.getInt("tapones_totales"));

					temporadas.add(temporada);
				}
			}
		}

		return temporadas;
	}
	
	public Partida obtenerUltimaPartida() throws SQLException {
		String sql = "SELECT id, nombre_jugador, equipo_actual, edad_actual, ovr_actual, "
				+ "potencial, edad_inicio_mejora, estancado "
				+ "FROM Partida ORDER BY id DESC LIMIT 1";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql);
				ResultSet resultado = sentencia.executeQuery()) {

			if (resultado.next()) {
				return new Partida(
						resultado.getInt("id"),
						resultado.getString("nombre_jugador"),
						resultado.getString("equipo_actual"),
						resultado.getInt("edad_actual"),
						resultado.getDouble("ovr_actual"),
						resultado.getInt("potencial"),
						resultado.getInt("edad_inicio_mejora"),
						resultado.getBoolean("estancado"));
			}
		}

		return null;
	}
}