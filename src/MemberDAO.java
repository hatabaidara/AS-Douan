import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) pour les opérations CRUD sur les membres.
 * Gère toutes les interactions avec la table 'membres' dans MySQL.
 */
public class MemberDAO {

    /**
     * Génère un numéro de licence unique au format "GYM-XXXXX"
     * basé sur le dernier ID en base.
     */
    public String generateLicenceNumber() {
        String licence = "GYM-00001";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM membres")) {
            if (rs.next()) {
                int nextId = rs.getInt(1) + 1;
                licence = String.format("GYM-%05d", nextId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return licence;
    }

    /**
     * Ajoute un nouveau membre dans la base de données.
     * @param m le membre à ajouter
     * @return true si l'ajout a réussi
     */
    public boolean addMember(Member m) {
        String sql = "INSERT INTO membres (licence_number, nom, prenom, telephone, mensualite, photo, date_inscription) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getLicenceNumber());
            ps.setString(2, m.getNom());
            ps.setString(3, m.getPrenom());
            ps.setString(4, m.getTelephone());
            ps.setDouble(5, m.getMensualite());
            ps.setString(6, m.getPhoto());
            ps.setString(7, m.getDateInscription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Met à jour les informations d'un membre existant.
     * @param m le membre avec les nouvelles informations
     * @return true si la mise à jour a réussi
     */
    public boolean updateMember(Member m) {
        String sql = "UPDATE membres SET nom=?, prenom=?, telephone=?, mensualite=?, photo=?, date_inscription=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getTelephone());
            ps.setDouble(4, m.getMensualite());
            ps.setString(5, m.getPhoto());
            ps.setString(6, m.getDateInscription());
            ps.setInt(7, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime un membre par son ID.
     * @param id l'identifiant du membre
     * @return true si la suppression a réussi
     */
    public boolean deleteMember(int id) {
        String sql = "DELETE FROM membres WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Récupère tous les membres de la base de données.
     * @return liste de tous les membres
     */
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM membres ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                members.add(extractMember(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return members;
    }

    /**
     * Recherche des membres par nom ou numéro de licence.
     * @param keyword le mot-clé de recherche
     * @return liste des membres correspondants
     */
    public List<Member> searchMembers(String keyword) {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM membres WHERE nom LIKE ? OR prenom LIKE ? OR licence_number LIKE ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                members.add(extractMember(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return members;
    }

    /**
     * Extrait un objet Member à partir d'un ResultSet.
     */
    private Member extractMember(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt("id"),
            rs.getString("licence_number"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("telephone"),
            rs.getDouble("mensualite"),
            rs.getString("photo"),
            rs.getString("date_inscription")
        );
    }
}
