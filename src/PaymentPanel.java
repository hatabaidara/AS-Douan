import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Panneau pour la gestion des paiements mensuels.
 */
public class PaymentPanel extends JPanel {

    private JTextField txtMemberId, txtAmount, txtMode, txtMonth, txtRecherche;
    private JComboBox<String> cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JProgressBar progressBar;
    private int selectedPaymentId = -1;
    private PaymentDAO dao = new PaymentDAO();

    public PaymentPanel() {
        setLayout(new BorderLayout());

        // En-tête
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 42, 86));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 12));
        JLabel title = new JLabel("💰 Gestion des Paiements");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);

        // Contenu central
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Formulaire
        JPanel formPanel = createFormPanel();
        contentPanel.add(formPanel, BorderLayout.WEST);

        // Tableau
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        // Barre de progression
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(0, 25));
        progressBar.setForeground(new Color(52, 152, 219));
        progressBar.setVisible(false);
        add(progressBar, BorderLayout.SOUTH);

        loadTableData();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Titre
        JLabel formTitle = new JLabel("📋 Formulaire Paiement");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(25, 42, 86));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(formTitle);
        panel.add(Box.createVerticalStrut(15));

        // ID Membre
        panel.add(createLabel("ID Membre :"));
        txtMemberId = createTextField();
        panel.add(txtMemberId);
        panel.add(Box.createVerticalStrut(10));

        // Montant
        panel.add(createLabel("Montant (DH) :"));
        txtAmount = createTextField();
        panel.add(txtAmount);
        panel.add(Box.createVerticalStrut(10));

        // Statut
        panel.add(createLabel("Statut :"));
        cbStatus = new JComboBox<>(new String[]{"Paye", "En retard", "A venir"});
        cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbStatus.setMaximumSize(new Dimension(310, 32));
        cbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(cbStatus);
        panel.add(Box.createVerticalStrut(10));

        // Mode
        panel.add(createLabel("Mode de paiement :"));
        txtMode = createTextField();
        panel.add(txtMode);
        panel.add(Box.createVerticalStrut(10));

        // Mois
        panel.add(createLabel("Mois (YYYY-MM) :"));
        txtMonth = createTextField();
        txtMonth.setText(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")));
        panel.add(txtMonth);
        panel.add(Box.createVerticalStrut(15));

        // Boutons
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonsPanel.setBackground(Color.WHITE);
        buttonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonsPanel.setMaximumSize(new Dimension(310, 80));

        JButton btnAjouter = createStyledButton("➕ Ajouter", new Color(39, 174, 96));
        btnAjouter.addActionListener(e -> addPayment());

        JButton btnModifier = createStyledButton("✏️ Modifier", new Color(243, 156, 18));
        btnModifier.addActionListener(e -> updatePayment());

        JButton btnSupprimer = createStyledButton("🗑️ Supprimer", new Color(231, 76, 60));
        btnSupprimer.addActionListener(e -> deletePayment());

        JButton btnReset = createStyledButton("🔄 Réinitialiser", new Color(25, 42, 86));
        btnReset.addActionListener(e -> resetForm());

        buttonsPanel.add(btnAjouter);
        buttonsPanel.add(btnModifier);
        buttonsPanel.add(btnSupprimer);
        buttonsPanel.add(btnReset);
        panel.add(buttonsPanel);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Recherche
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(Color.WHITE);
        JLabel searchLabel = new JLabel("🔍 Rechercher :");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchPanel.add(searchLabel, BorderLayout.WEST);
        txtRecherche = new JTextField();
        txtRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRecherche.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        txtRecherche.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchPayments();
            }
        });
        searchPanel.add(txtRecherche, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Tableau
        String[] columns = {"ID", "ID Membre", "Montant", "Statut", "Mode", "Mois", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(25, 42, 86));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bouton alertes
        JButton btnAlertes = createStyledButton("🚨 Voir retards", new Color(231, 76, 60));
        btnAlertes.addActionListener(e -> showLatePayments());
        panel.add(btnAlertes, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(25, 42, 86));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(310, 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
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

    private void addPayment() {
        if (!validateForm()) return;
        Payment p = new Payment();
        p.setMemberId(Integer.parseInt(txtMemberId.getText().trim()));
        p.setAmount(Double.parseDouble(txtAmount.getText().trim()));
        p.setStatus((String) cbStatus.getSelectedItem());
        p.setMode(txtMode.getText().trim());
        p.setMonth(txtMonth.getText().trim());
        p.setDate(LocalDate.now().toString());

        showProgress(() -> {
            if (dao.addPayment(p)) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Paiement ajouté !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    buildDaoErrorMessage("Erreur lors de l'ajout du paiement."),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private void updatePayment() {
        if (selectedPaymentId == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ Sélectionnez un paiement.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;
        Payment p = new Payment();
        p.setId(selectedPaymentId);
        p.setMemberId(Integer.parseInt(txtMemberId.getText().trim()));
        p.setAmount(Double.parseDouble(txtAmount.getText().trim()));
        p.setStatus((String) cbStatus.getSelectedItem());
        p.setMode(txtMode.getText().trim());
        p.setMonth(txtMonth.getText().trim());
        p.setDate(LocalDate.now().toString());

        showProgress(() -> {
            if (dao.updatePayment(p)) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Paiement modifié !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    buildDaoErrorMessage("Erreur lors de la modification du paiement."),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private void deletePayment() {
        if (selectedPaymentId == -1) return;
        int confirm = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(this), "Supprimer ce paiement ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            showProgress(() -> {
                if (dao.deletePayment(selectedPaymentId)) {
                    JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    resetForm();
                    loadTableData();
                } else {
                    JOptionPane.showMessageDialog(
                        SwingUtilities.getWindowAncestor(this),
                        buildDaoErrorMessage("Erreur lors de la suppression du paiement."),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            });
        }
    }

    private void searchPayments() {
        String keyword = txtRecherche.getText().trim();
        List<Payment> payments = keyword.isEmpty() ? dao.getAllPayments() : dao.searchPayments(keyword);
        populateTable(payments);
    }

    private void loadTableData() {
        populateTable(dao.getAllPayments());
    }

    private void populateTable(List<Payment> payments) {
        tableModel.setRowCount(0);
        for (Payment p : payments) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getMemberId(), p.getAmount() + " DH", p.getStatus(), p.getMode(), p.getMonth(), p.getDate()
            });
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedPaymentId = (int) tableModel.getValueAt(row, 0);
            txtMemberId.setText(tableModel.getValueAt(row, 1).toString());
            String amtStr = tableModel.getValueAt(row, 2).toString().replace(" DH", "");
            txtAmount.setText(amtStr);
            cbStatus.setSelectedItem(tableModel.getValueAt(row, 3).toString());
            txtMode.setText(tableModel.getValueAt(row, 4).toString());
            txtMonth.setText(tableModel.getValueAt(row, 5).toString());
        }
    }

    private void resetForm() {
        txtMemberId.setText("");
        txtAmount.setText("");
        txtMode.setText("");
        txtMonth.setText(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")));
        cbStatus.setSelectedIndex(0);
        selectedPaymentId = -1;
        table.clearSelection();
    }

    private boolean validateForm() {
        if (txtMemberId.getText().trim().isEmpty() || txtAmount.getText().trim().isEmpty() || txtMode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ Remplissez tous les champs.", "Champs manquants", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Integer.parseInt(txtMemberId.getText().trim());
            Double.parseDouble(txtAmount.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ ID et montant doivent être numériques.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private String buildDaoErrorMessage(String fallback) {
        String details = dao.getLastError();
        if (details == null || details.trim().isEmpty()) {
            return "❌ " + fallback;
        }
        return "❌ " + fallback + "\n\nDétail technique:\n" + details;
    }

    private void showLatePayments() {
        List<Payment> late = dao.getLatePayments();
        String stats = dao.getMonthlyStats();
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Retards :\n" + late.size() + " paiements en retard.\n\n" + stats, "Alertes", JOptionPane.WARNING_MESSAGE);
    }

    private void showProgress(Runnable action) {
        progressBar.setVisible(true);
        progressBar.setValue(0);
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i += 10) {
                    Thread.sleep(50);
                    publish(i);
                }
                return null;
            }
            @Override
            protected void process(java.util.List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }
            @Override
            protected void done() {
                action.run();
                progressBar.setVisible(false);
            }
        };
        worker.execute();
    }
}
