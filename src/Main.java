/**
 * Point d'entrée de l'application de gestion de salle de sport.
 * Lance l'interface principale GymDashboard.
 */
public class Main {
    public static void main(String[] args) {
        // Lancer l'interface sur le thread EDT (Event Dispatch Thread)
        javax.swing.SwingUtilities.invokeLater(() -> {
            new GymDashboard().setVisible(true);
        });
    }
}
