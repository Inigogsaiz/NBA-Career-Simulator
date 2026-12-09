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
import domain.Contrato;
import domain.Evento;
import domain.Retirada;
import domain.Traspaso;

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
				+ "anio_inicio INTEGER NOT NULL, "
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
				+ "PRIMARY KEY (id_partida, anio_inicio), "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";
		
		String sqlContrato = "CREATE TABLE IF NOT EXISTS Contrato ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "id_partida INTEGER NOT NULL, "
				+ "equipo TEXT NOT NULL, "
				+ "liga TEXT NOT NULL, "
				+ "salario_anual REAL NOT NULL, "
				+ "duracion_anios INTEGER NOT NULL, "
				+ "anios_restantes INTEGER NOT NULL, "
				+ "rol TEXT NOT NULL, "
				+ "temporada_inicio INTEGER NOT NULL, "
				+ "activo INTEGER NOT NULL, "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";

		String sqlEvento = "CREATE TABLE IF NOT EXISTS Evento ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "id_partida INTEGER NOT NULL, "
				+ "anio_inicio INTEGER NOT NULL, "
				+ "tipo TEXT NOT NULL, "
				+ "titulo TEXT NOT NULL, "
				+ "descripcion TEXT NOT NULL, "
				+ "decision TEXT NOT NULL, "
				+ "impacto_ovr REAL NOT NULL, "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";

		String sqlTraspaso = "CREATE TABLE IF NOT EXISTS Traspaso ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "id_partida INTEGER NOT NULL, "
				+ "anio_inicio INTEGER NOT NULL, "
				+ "equipo_anterior TEXT NOT NULL, "
				+ "equipo_nuevo TEXT NOT NULL, "
				+ "detalles TEXT NOT NULL, "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";

		String sqlRetirada = "CREATE TABLE IF NOT EXISTS Retirada ("
				+ "id_partida INTEGER PRIMARY KEY, "
				+ "anio_retirada INTEGER NOT NULL, "
				+ "edad_retirada INTEGER NOT NULL, "
				+ "tipo_retirada TEXT NOT NULL, "
				+ "resumen_carrera TEXT NOT NULL, "
				+ "estadisticas TEXT NOT NULL, "
				+ "FOREIGN KEY (id_partida) REFERENCES Partida(id))";

		try (Connection conexion = abrirConexion()) {
			try (PreparedStatement sentencia = conexion.prepareStatement(sqlPartida)) {
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(sqlTemporada)) {
				sentencia.executeUpdate();
			}
			
			try (PreparedStatement sentencia = conexion.prepareStatement(sqlContrato)) {
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(sqlEvento)) {
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(sqlTraspaso)) {
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(sqlRetirada)) {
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
				+ "(id_partida, anio_inicio, equipo, edad_inicial, ovr_inicial, ovr_final, "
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
				insertar.setInt(2, temporada.getAnioInicio());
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
		String sqlRetirada = "DELETE FROM Retirada WHERE id_partida = ?";
		String sqlTraspasos = "DELETE FROM Traspaso WHERE id_partida = ?";
		String sqlEventos = "DELETE FROM Evento WHERE id_partida = ?";
		String sqlContratos = "DELETE FROM Contrato WHERE id_partida = ?";
		String sqlTemporadas = "DELETE FROM Temporada WHERE id_partida = ?";
		String sqlPartida = "DELETE FROM Partida WHERE id = ?";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement borrarTemporadas = conexion.prepareStatement(sqlTemporadas);
					PreparedStatement borrarPartida = conexion.prepareStatement(sqlPartida);
					PreparedStatement borrarRetirada = conexion.prepareStatement(sqlRetirada);
					PreparedStatement borrarTraspasos = conexion.prepareStatement(sqlTraspasos);
					PreparedStatement borrarEventos = conexion.prepareStatement(sqlEventos);
					PreparedStatement borrarContratos = conexion.prepareStatement(sqlContratos)
			) {
				
				borrarRetirada.setInt(1, idPartida);
				borrarRetirada.executeUpdate();

				borrarTraspasos.setInt(1, idPartida);
				borrarTraspasos.executeUpdate();

				borrarEventos.setInt(1, idPartida);
				borrarEventos.executeUpdate();

				borrarContratos.setInt(1, idPartida);
				borrarContratos.executeUpdate();
				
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

		String sql = "SELECT anio_inicio, equipo, edad_inicial, ovr_inicial, ovr_final, "
				+ "partidos_jugados, minutos_totales, puntos_totales, rebotes_totales, "
				+ "asistencias_totales, robos_totales, tapones_totales "
				+ "FROM Temporada WHERE id_partida = ? ORDER BY anio_inicio";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet resultado = sentencia.executeQuery()) {
				while (resultado.next()) {
					Temporada temporada = new Temporada(
							resultado.getInt("anio_inicio"),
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
				return leerPartida(resultado);
			}
		}

		return null;
	}
	
	public List<Partida> obtenerPartidas() throws SQLException {
		List<Partida> partidas = new ArrayList<>();
		String sql = "SELECT id, nombre_jugador, equipo_actual, edad_actual, ovr_actual, "
				+ "potencial, edad_inicio_mejora, estancado "
				+ "FROM Partida ORDER BY id DESC";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql);
				ResultSet resultado = sentencia.executeQuery()) {

			while (resultado.next()) {
				partidas.add(leerPartida(resultado));
			}
		}

		return partidas;
	}

	private Partida leerPartida(ResultSet resultado) throws SQLException {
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
	
	public Contrato insertarContrato(Contrato contrato) throws SQLException {
		String sqlDesactivar = "UPDATE Contrato SET activo = 0 WHERE id_partida = ? AND activo = 1";
		String sqlInsertar = "INSERT INTO Contrato "
				+ "(id_partida, equipo, liga, salario_anual, duracion_anios, anios_restantes, rol, temporada_inicio, activo) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		String sqlActualizarPartida = "UPDATE Partida SET equipo_actual = ? WHERE id = ?";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement desactivar = conexion.prepareStatement(sqlDesactivar);
					PreparedStatement insertar = conexion.prepareStatement(sqlInsertar, PreparedStatement.RETURN_GENERATED_KEYS);
					PreparedStatement actualizarPartida = conexion.prepareStatement(sqlActualizarPartida)) {

				desactivar.setInt(1, contrato.getIdPartida());
				desactivar.executeUpdate();

				insertar.setInt(1, contrato.getIdPartida());
				insertar.setString(2, contrato.getEquipo());
				insertar.setString(3, contrato.getLiga());
				insertar.setDouble(4, contrato.getSalarioAnual());
				insertar.setInt(5, contrato.getDuracionAnios());
				insertar.setInt(6, contrato.getAniosRestantes());
				insertar.setString(7, contrato.getRol());
				insertar.setInt(8, contrato.getTemporadaInicio());
				insertar.setBoolean(9, contrato.isActivo());
				insertar.executeUpdate();

				try (ResultSet rs = insertar.getGeneratedKeys()) {
					if (rs.next()) {
						contrato.setId(rs.getInt(1));
					}
				}

				actualizarPartida.setString(1, contrato.getEquipo());
				actualizarPartida.setInt(2, contrato.getIdPartida());
				actualizarPartida.executeUpdate();

				conexion.commit();
				return contrato;
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}

	public void actualizarContrato(Contrato contrato) throws SQLException {
		String sql = "UPDATE Contrato SET equipo = ?, liga = ?, anios_restantes = ?, activo = ? WHERE id = ?";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setString(1, contrato.getEquipo());
			sentencia.setString(2, contrato.getLiga());
			sentencia.setInt(3, contrato.getAniosRestantes());
			sentencia.setBoolean(4, contrato.isActivo());
			sentencia.setInt(5, contrato.getId());
			sentencia.executeUpdate();
		}
	}

	public Contrato obtenerContratoActivo(int idPartida) throws SQLException {
		String sql = "SELECT id, id_partida, equipo, liga, salario_anual, duracion_anios, "
				+ "anios_restantes, rol, temporada_inicio, activo "
				+ "FROM Contrato WHERE id_partida = ? AND activo = 1 ORDER BY id DESC LIMIT 1";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet rs = sentencia.executeQuery()) {
				if (rs.next()) {
					return new Contrato(
							rs.getInt("id"),
							rs.getInt("id_partida"),
							rs.getString("equipo"),
							rs.getString("liga"),
							rs.getDouble("salario_anual"),
							rs.getInt("duracion_anios"),
							rs.getInt("anios_restantes"),
							rs.getString("rol"),
							rs.getInt("temporada_inicio"),
							rs.getBoolean("activo"));
				}
			}
		}

		return null;
	}

	public Evento guardarEvento(Evento evento, double nuevoOvr) throws SQLException {
		String sqlEvento = "INSERT INTO Evento "
				+ "(id_partida, anio_inicio, tipo, titulo, descripcion, decision, impacto_ovr) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		String sqlPartida = "UPDATE Partida SET ovr_actual = ? WHERE id = ?";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement insertar = conexion.prepareStatement(sqlEvento, PreparedStatement.RETURN_GENERATED_KEYS);
					PreparedStatement actualizar = conexion.prepareStatement(sqlPartida)) {

				insertar.setInt(1, evento.getIdPartida());
				insertar.setInt(2, evento.getAnioInicio());
				insertar.setString(3, evento.getTipo());
				insertar.setString(4, evento.getTitulo());
				insertar.setString(5, evento.getDescripcion());
				insertar.setString(6, evento.getDecisionTomada());
				insertar.setDouble(7, evento.getImpactoOvrAplicado());
				insertar.executeUpdate();

				try (ResultSet rs = insertar.getGeneratedKeys()) {
					if (rs.next()) {
						evento.setId(rs.getInt(1));
					}
				}

				actualizar.setDouble(1, nuevoOvr);
				actualizar.setInt(2, evento.getIdPartida());
				actualizar.executeUpdate();

				conexion.commit();
				return evento;
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}

	public List<Evento> obtenerEventos(int idPartida) throws SQLException {
		List<Evento> eventos = new ArrayList<>();
		String sql = "SELECT id, id_partida, anio_inicio, tipo, titulo, descripcion, decision, impacto_ovr "
				+ "FROM Evento WHERE id_partida = ? ORDER BY id DESC";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet rs = sentencia.executeQuery()) {
				while (rs.next()) {
					eventos.add(new Evento(
							rs.getInt("id"),
							rs.getInt("id_partida"),
							rs.getInt("anio_inicio"),
							rs.getString("tipo"),
							rs.getString("titulo"),
							rs.getString("descripcion"),
							rs.getString("decision"),
							rs.getDouble("impacto_ovr")));
				}
			}
		}

		return eventos;
	}

	public Traspaso registrarTraspaso(Traspaso traspaso) throws SQLException {
		String sqlInsertar = "INSERT INTO Traspaso "
				+ "(id_partida, anio_inicio, equipo_anterior, equipo_nuevo, detalles) "
				+ "VALUES (?, ?, ?, ?, ?)";
		String sqlActualizarPartida = "UPDATE Partida SET equipo_actual = ? WHERE id = ?";
		String sqlActualizarContrato = "UPDATE Contrato SET equipo = ? WHERE id_partida = ? AND activo = 1";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement insertar = conexion.prepareStatement(sqlInsertar, PreparedStatement.RETURN_GENERATED_KEYS);
					PreparedStatement actualizarPartida = conexion.prepareStatement(sqlActualizarPartida);
					PreparedStatement actualizarContrato = conexion.prepareStatement(sqlActualizarContrato)) {

				insertar.setInt(1, traspaso.getIdPartida());
				insertar.setInt(2, traspaso.getAnioInicio());
				insertar.setString(3, traspaso.getEquipoAnterior());
				insertar.setString(4, traspaso.getEquipoNuevo());
				insertar.setString(5, traspaso.getDetalles());
				insertar.executeUpdate();

				try (ResultSet rs = insertar.getGeneratedKeys()) {
					if (rs.next()) {
						traspaso.setId(rs.getInt(1));
					}
				}

				actualizarPartida.setString(1, traspaso.getEquipoNuevo());
				actualizarPartida.setInt(2, traspaso.getIdPartida());
				actualizarPartida.executeUpdate();

				actualizarContrato.setString(1, traspaso.getEquipoNuevo());
				actualizarContrato.setInt(2, traspaso.getIdPartida());
				actualizarContrato.executeUpdate();

				conexion.commit();
				return traspaso;
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}

	public List<Traspaso> obtenerTraspasos(int idPartida) throws SQLException {
		List<Traspaso> traspasos = new ArrayList<>();
		String sql = "SELECT id, id_partida, anio_inicio, equipo_anterior, equipo_nuevo, detalles "
				+ "FROM Traspaso WHERE id_partida = ? ORDER BY id DESC";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet rs = sentencia.executeQuery()) {
				while (rs.next()) {
					traspasos.add(new Traspaso(
							rs.getInt("id"),
							rs.getInt("id_partida"),
							rs.getInt("anio_inicio"),
							rs.getString("equipo_anterior"),
							rs.getString("equipo_nuevo"),
							rs.getString("detalles")));
				}
			}
		}

		return traspasos;
	}

	public void guardarRetirada(Retirada retirada) throws SQLException {
		String sqlRetirada = "INSERT OR REPLACE INTO Retirada "
				+ "(id_partida, anio_retirada, edad_retirada, tipo_retirada, resumen_carrera, estadisticas) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		String sqlDesactivarContratos = "UPDATE Contrato SET activo = 0 WHERE id_partida = ? AND activo = 1";

		try (Connection conexion = abrirConexion()) {
			conexion.setAutoCommit(false);

			try (PreparedStatement insertar = conexion.prepareStatement(sqlRetirada);
					PreparedStatement desactivar = conexion.prepareStatement(sqlDesactivarContratos)) {

				insertar.setInt(1, retirada.getIdPartida());
				insertar.setInt(2, retirada.getAnioRetirada());
				insertar.setInt(3, retirada.getEdadRetirada());
				insertar.setString(4, retirada.getTipoRetirada());
				insertar.setString(5, retirada.getResumenCarrera());
				insertar.setString(6, retirada.getEstadisticas());
				insertar.executeUpdate();

				desactivar.setInt(1, retirada.getIdPartida());
				desactivar.executeUpdate();

				conexion.commit();
			} catch (SQLException e) {
				conexion.rollback();
				throw e;
			}
		}
	}

	public Retirada obtenerRetirada(int idPartida) throws SQLException {
		String sql = "SELECT id_partida, anio_retirada, edad_retirada, tipo_retirada, resumen_carrera, estadisticas "
				+ "FROM Retirada WHERE id_partida = ?";

		try (Connection conexion = abrirConexion();
				PreparedStatement sentencia = conexion.prepareStatement(sql)) {

			sentencia.setInt(1, idPartida);

			try (ResultSet rs = sentencia.executeQuery()) {
				if (rs.next()) {
					return new Retirada(
							rs.getInt("id_partida"),
							rs.getInt("anio_retirada"),
							rs.getInt("edad_retirada"),
							rs.getString("tipo_retirada"),
							rs.getString("resumen_carrera"),
							rs.getString("estadisticas"));
				}
			}
		}

		return null;
	}
}