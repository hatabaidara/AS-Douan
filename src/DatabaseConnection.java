import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitaire pour la connexion à la base de données MySQL.
 * Modifiez les constantes URL, USER et PASSWORD selon votre configuration.
 */
public class DatabaseConnection {

    // Paramètres de connexion MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/gym_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Douan2026!"; // Mettez votre mot de passe MySQL ici

    /**
     * Retourne une connexion active à la base de données.
     * @return Connection objet de connexion JDBC
     * @throws SQLException si la connexion échoue
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
