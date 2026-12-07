package db;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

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
		return DriverManager.getConnection(cadenaConexion);
	}
}