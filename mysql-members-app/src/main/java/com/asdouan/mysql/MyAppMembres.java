package com.asdouan.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MyAppMembres {

    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DATABASE = "myapp";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String ROOT_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    public static class Membre {
        private final String nom;
        private final String prenom;
        private final int age;
        private final String ville;
        private final String telephone;
        private final String numeroLicence;

        public Membre(String nom, String prenom, int age, String ville, String telephone, String numeroLicence) {
            this.nom = nom;
            this.prenom = prenom;
            this.age = age;
            this.ville = ville;
            this.telephone = telephone;
            this.numeroLicence = numeroLicence;
        }
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            createDatabaseIfNotExists();
            createTableIfNotExists();

            insertMembre(new Membre("Diallo", "Aminata", 24, "Dakar", "771234567", "LIC-001"));
            insertMembre(new Membre("Ba", "Ibrahima", 29, "Thies", "781112233", "LIC-002"));

            int total = countMembres();
            System.out.println("Nombre total de membres: " + total);
            afficherTousLesMembres();
        } catch (Exception e) {
            System.err.println("Erreur application: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Connection getConnectionToRoot() throws SQLException {
        return DriverManager.getConnection(ROOT_URL, USER, PASSWORD);
    }

    private static Connection getConnectionToDb() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    public static void createDatabaseIfNotExists() throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS " + DATABASE;
        try (Connection conn = getConnectionToRoot(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Base '" + DATABASE + "' prête.");
        }
    }

    public static void createTableIfNotExists() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS membres (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nom VARCHAR(50),
                prenom VARCHAR(50),
                age INT,
                ville VARCHAR(50),
                telephone VARCHAR(20),
                numero_licence VARCHAR(20)
            )
            """;
        try (Connection conn = getConnectionToDb(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Table 'membres' prête.");
        }
    }

    public static void insertMembre(Membre m) throws SQLException {
        String sql = "INSERT INTO membres (nom, prenom, age, ville, telephone, numero_licence) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnectionToDb(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.nom);
            ps.setString(2, m.prenom);
            ps.setInt(3, m.age);
            ps.setString(4, m.ville);
            ps.setString(5, m.telephone);
            ps.setString(6, m.numeroLicence);
            ps.executeUpdate();
            System.out.println("Membre inséré: " + m.nom + " " + m.prenom);
        }
    }

    public static int countMembres() throws SQLException {
        String sql = "SELECT COUNT(*) FROM membres";
        try (Connection conn = getConnectionToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public static void afficherTousLesMembres() throws SQLException {
        String sql = "SELECT id, nom, prenom, age, ville, telephone, numero_licence FROM membres ORDER BY id";
        try (Connection conn = getConnectionToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("=== Liste des membres ===");
            while (rs.next()) {
                System.out.printf(
                    "ID=%d | %s %s | age=%d | ville=%s | telephone=%s | licence=%s%n",
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getInt("age"),
                    rs.getString("ville"),
                    rs.getString("telephone"),
                    rs.getString("numero_licence")
                );
            }
        }
    }
}
