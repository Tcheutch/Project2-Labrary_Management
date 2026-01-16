import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestion de la connexion PostgreSQL.
 * - Priorité aux variables d'environnement : DB_URL, DB_USER, DB_PASSWORD
 * - Valeurs par défaut possibles pour TP local.
 */
public final class DBConnection {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/bibliotheque";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "dotf";

    private DBConnection() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {
        String url = getenvOrDefault("DB_URL", DEFAULT_URL);
        String user = getenvOrDefault("DB_USER", DEFAULT_USER);
        String password = getenvOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static String getenvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
