import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) pour les opérations CRUD sur les paiements.
 * Inclut détection des retards et statistiques mensuelles.
 */
public class PaymentDAO {

    /**
     * Ajoute un nouveau paiement.
     */
    public boolean addPayment(Payment p) {
        String sql = "INSERT INTO paiements (member_id, amount, status, mode, month, date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getMemberId());
            ps.setDouble(2, p.getAmount());
            ps.setString(3, p.getStatus());
            ps.setString(4, p.getMode());
            ps.setString(5, p.getMonth());
            ps.setString(6, p.getDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Met à jour un paiement.
     */
    public boolean updatePayment(Payment p) {
        String sql = "UPDATE paiements SET amount=?, status=?, mode=?, month=?, date=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, p.getAmount());
            ps.setString(2, p.getStatus());
            ps.setString(3, p.getMode());
            ps.setString(4, p.getMonth());
            ps.setString(5, p.getDate());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime un paiement.
     */
    public boolean deletePayment(int id) {
        String sql = "DELETE FROM paiements WHERE id=?";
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
     * Récupère tous les paiements.
     */
    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM paiements ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                payments.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    /**
     * Recherche des paiements par membre ou statut.
     */
    public List<Payment> searchPayments(String keyword) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.*, m.nom, m.prenom FROM paiements p JOIN membres m ON p.member_id = m.id WHERE m.nom LIKE ? OR m.prenom LIKE ? OR p.status LIKE ? ORDER BY p.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                payments.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    /**
     * Détecte les paiements en retard (non payés pour le mois actuel).
     */
    public List<Payment> getLatePayments() {
        List<Payment> late = new ArrayList<>();
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String sql = "SELECT * FROM paiements WHERE month = ? AND status != 'Payé'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                late.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return late;
    }

    /**
     * Statistiques mensuelles : total payé, en retard, etc.
     */
    public String getMonthlyStats() {
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String sql = "SELECT status, COUNT(*) as count, SUM(amount) as total FROM paiements WHERE month = ? GROUP BY status";
        StringBuilder stats = new StringBuilder("Statistiques pour " + currentMonth + ":\n");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                stats.append(rs.getString("status")).append(": ").append(rs.getInt("count")).append(" paiements, Total: ").append(rs.getDouble("total")).append(" DH\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats.toString();
    }

    private Payment extractPayment(ResultSet rs) throws SQLException {
        return new Payment(
            rs.getInt("id"),
            rs.getInt("member_id"),
            rs.getDouble("amount"),
            rs.getString("status"),
            rs.getString("mode"),
            rs.getString("month"),
            rs.getString("date")
        );
    }
}
