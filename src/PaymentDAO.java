import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) pour les operations CRUD sur les paiements.
 */
public class PaymentDAO {

    private String lastError;

    public String getLastError() {
        return lastError;
    }

    private void clearError() {
        lastError = null;
    }

    private void setError(SQLException e, String operation) {
        lastError = operation + " | SQLState=" + e.getSQLState() + " | Code=" + e.getErrorCode() + " | " + e.getMessage();
        e.printStackTrace();
    }

    /**
     * Ajoute un nouveau paiement.
     */
    public boolean addPayment(Payment p) {
        String sql = "INSERT INTO paiements (member_id, amount, status, mode, month, date) VALUES (?, ?, ?, ?, ?, ?)";
        clearError();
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
            setError(e, "Ajout paiement");
            return false;
        }
    }

    /**
     * Met a jour un paiement.
     */
    public boolean updatePayment(Payment p) {
        String sql = "UPDATE paiements SET amount=?, status=?, mode=?, month=?, date=? WHERE id=?";
        clearError();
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
            setError(e, "Modification paiement");
            return false;
        }
    }

    /**
     * Supprime un paiement.
     */
    public boolean deletePayment(int id) {
        String sql = "DELETE FROM paiements WHERE id=?";
        clearError();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            setError(e, "Suppression paiement");
            return false;
        }
    }

    /**
     * Recupere tous les paiements.
     */
    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM paiements ORDER BY id DESC";
        clearError();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                payments.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            setError(e, "Chargement paiements");
        }
        return payments;
    }

    /**
     * Recherche des paiements par membre ou statut.
     */
    public List<Payment> searchPayments(String keyword) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.*, m.nom, m.prenom FROM paiements p JOIN membres m ON p.member_id = m.id WHERE m.nom LIKE ? OR m.prenom LIKE ? OR p.status LIKE ? ORDER BY p.id DESC";
        clearError();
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
            setError(e, "Recherche paiements");
        }
        return payments;
    }

    /**
     * Detecte les paiements en retard (non payes pour le mois actuel).
     */
    public List<Payment> getLatePayments() {
        List<Payment> late = new ArrayList<>();
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String sql = "SELECT * FROM paiements WHERE month = ? AND LOWER(status) NOT LIKE 'pay%'";
        clearError();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                late.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            setError(e, "Detection retards");
        }
        return late;
    }

    /**
     * Statistiques mensuelles : total paye, en retard, etc.
     */
    public String getMonthlyStats() {
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String sql = "SELECT status, COUNT(*) as count, SUM(amount) as total FROM paiements WHERE month = ? GROUP BY status";
        StringBuilder stats = new StringBuilder("Statistiques pour " + currentMonth + ":\n");
        clearError();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                stats.append(rs.getString("status"))
                    .append(": ")
                    .append(rs.getInt("count"))
                    .append(" paiements, Total: ")
                    .append(rs.getDouble("total"))
                    .append(" DH\n");
            }
        } catch (SQLException e) {
            setError(e, "Stats mensuelles");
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
