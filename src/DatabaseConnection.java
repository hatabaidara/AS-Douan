import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitaire pour la connexion a la base de donnees MySQL.
 * Vous pouvez surcharger la configuration avec ces variables d'environnement :
 * - AS_DOUAN_DB_URL
 * - AS_DOUAN_DB_USER
 * - AS_DOUAN_DB_PASSWORD
 */
public class DatabaseConnection {

    private static final String URL = getEnvOrDefault(
        "AS_DOUAN_DB_URL",
        "jdbc:mysql://localhost:3306/gym_db?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=10000&serverTimezone=UTC"
    );
    private static final String USER = getEnvOrDefault("AS_DOUAN_DB_USER", "root");
    private static final String PASSWORD = getEnvOrDefault("AS_DOUAN_DB_PASSWORD", "Douan2026!");

    private static String getEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    /**
     * Retourne une connexion active a la base de donnees.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

