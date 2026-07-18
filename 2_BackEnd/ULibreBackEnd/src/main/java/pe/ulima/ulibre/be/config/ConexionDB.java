package pe.ulima.ulibre.be.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza la conexion JDBC a PostgreSQL. A diferencia de la referencia,
 * ULibre abre UNA conexion por peticion (no una Connection estatica compartida),
 * para que las transacciones de aforo sean seguras bajo concurrencia.
 */
public class ConexionDB {

    private static final String URL = ConfiguracionApp.obtener("db.url");
    private static final String USER = ConfiguracionApp.obtener("db.user");
    private static final String PASS = ConfiguracionApp.obtener("db.password");

    private ConexionDB() {
    }

    /** Devuelve una NUEVA conexion. Quien la obtiene es responsable de cerrarla. */
    public static Connection getConexion() throws SQLException {
        if (URL == null || USER == null || PASS == null) {
            throw new SQLException("Propiedades de BD no cargadas. Verifique config.properties o variables de entorno.");
        }
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver de PostgreSQL no encontrado.", e);
        }
    }
}
