package cl.duoc.aseomayoristamanagementsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra las conexiones JDBC con MySQL.
 *
 * Las credenciales se leen desde variables de entorno para evitar almacenarlas
 * directamente en el código fuente.
 */
public final class DatabaseConnection {

    private static final String URL = System.getenv().getOrDefault(
            "ASEO_DB_URL",
            "jdbc:mysql://localhost:3306/aseomayorista_db"
                    + "?useSSL=false&serverTimezone=America/Santiago"
                    + "&allowPublicKeyRetrieval=true"
    );

    private static final String USUARIO = System.getenv().getOrDefault("ASEO_DB_USER", "root");
    private static final String CONTRASENA = System.getenv().getOrDefault("ASEO_DB_PASSWORD", "");

    private DatabaseConnection() {
        // Evita instanciar esta clase de utilidades.
    }

    /** Obtiene una conexión nueva a la base de datos. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
