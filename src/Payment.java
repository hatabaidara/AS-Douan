/**
 * Modèle représentant un paiement mensuel d'un membre.
 */
public class Payment {

    private int id;
    private int memberId;
    private double amount;
    private String status; // "Payé", "En retard", "À venir"
    private String mode; // "Espèces", "Carte", "Virement"
    private String month; // "2026-03"
    private String date; // Date du paiement

    // Constructeurs
    public Payment() {}

    public Payment(int id, int memberId, double amount, String status, String mode, String month, String date) {
        this.id = id;
        this.memberId = memberId;
        this.amount = amount;
        this.status = status;
        this.mode = mode;
        this.month = month;
        this.date = date;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
