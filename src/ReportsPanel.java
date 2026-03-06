import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panneau pour les rapports et export des données.
 */
public class ReportsPanel extends JPanel {

    private JTextArea txtReports;
    private JButton btnGenerateReport, btnExportMembers, btnExportPayments;

    public ReportsPanel() {
        setLayout(new BorderLayout());

        // En-tête
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 42, 86));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 12));
        JLabel title = new JLabel("📊 Rapports et Export");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);

        // Contenu central
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Boutons
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);

        btnGenerateReport = createStyledButton("📈 Générer Rapport Mensuel", new Color(52, 152, 219));
        btnGenerateReport.addActionListener(e -> generateReport());

        btnExportMembers = createStyledButton("📤 Exporter Membres (CSV)", new Color(39, 174, 96));
        btnExportMembers.addActionListener(e -> exportMembers());

        btnExportPayments = createStyledButton("📤 Exporter Paiements (CSV)", new Color(243, 156, 18));
        btnExportPayments.addActionListener(e -> exportPayments());

        buttonsPanel.add(btnGenerateReport);
        buttonsPanel.add(btnExportMembers);
        buttonsPanel.add(btnExportPayments);
        contentPanel.add(buttonsPanel, BorderLayout.NORTH);

        // Zone de texte pour rapports
        txtReports = new JTextArea();
        txtReports.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReports.setEditable(false);
        txtReports.setBackground(Color.WHITE);
        txtReports.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        JScrollPane scrollPane = new JScrollPane(txtReports);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Rapport Généré"));
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    private void generateReport() {
        PaymentDAO paymentDAO = new PaymentDAO();
        MemberDAO memberDAO = new MemberDAO();

        String report = "Rapport Mensuel - " + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")) + "\n\n";
        report += "Statistiques Membres :\n";
        report += "- Total membres : " + memberDAO.getAllMembers().size() + "\n\n";

        report += "Statistiques Paiements :\n";
        report += paymentDAO.getMonthlyStats();

        txtReports.setText(report);
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Rapport généré !", "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportMembers() {
        MemberDAO dao = new MemberDAO();
        List<Member> members = dao.getAllMembers();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("membres.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
                writer.write("ID,Licence,Nom,Prénom,Téléphone,Mensualité,Date Inscription\n");
                for (Member m : members) {
                    writer.write(m.getId() + "," + m.getLicenceNumber() + "," + m.getNom() + "," + m.getPrenom() + "," +
                            m.getTelephone() + "," + m.getMensualite() + "," + m.getDateInscription() + "\n");
                }
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Export réussi : " + chooser.getSelectedFile().getName(), "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Erreur export : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportPayments() {
        PaymentDAO dao = new PaymentDAO();
        List<Payment> payments = dao.getAllPayments();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("paiements.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
                writer.write("ID,ID Membre,Montant,Statut,Mode,Mois,Date\n");
                for (Payment p : payments) {
                    writer.write(p.getId() + "," + p.getMemberId() + "," + p.getAmount() + "," + p.getStatus() + "," +
                            p.getMode() + "," + p.getMonth() + "," + p.getDate() + "\n");
                }
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Export réussi : " + chooser.getSelectedFile().getName(), "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Erreur export : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
