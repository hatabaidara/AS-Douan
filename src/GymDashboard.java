import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface principale de l'application de gestion de salle de sport.
 * Contient le formulaire, le tableau des membres et les boutons d'action.
 */
public class GymDashboard extends JFrame {

    // Couleurs du thème
    private static final Color BLEU_NUIT = new Color(25, 42, 86);
    private static final Color GRIS_CLAIR = new Color(236, 240, 241);
    private static final Color BLANC_CASSE = new Color(253, 254, 254);
    private static final Color BLEU_ACCENT = new Color(52, 152, 219);
    private static final Color ROUGE = new Color(231, 76, 60);
    private static final Color VERT = new Color(39, 174, 96);
    private static final Color ORANGE = new Color(243, 156, 18);

    // Composants du formulaire
    private JTextField txtNom, txtPrenom, txtTelephone, txtMensualite, txtRecherche;
    private JLabel lblLicence, lblPhoto, lblPhotoPreview;
    private JProgressBar progressBar;
    private String photoPath = "";
    private int selectedMemberId = -1;

    // Tableau
    private JTable table;
    private DefaultTableModel tableModel;

    // DAO
    private MemberDAO dao = new MemberDAO();

    public GymDashboard() {
        setTitle("🏋️ AS Douan - Gestion de Salle de Sport");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();

        // Onglet Membres
        JPanel memberPanel = createMemberPanel();
        tabbedPane.addTab("👥 Membres", memberPanel);

        // Onglet Paiements
        JPanel paymentPanel = new PaymentPanel();
        tabbedPane.addTab("💰 Paiements", paymentPanel);

        // Onglet Rapports
        JPanel reportsPanel = new ReportsPanel();
        tabbedPane.addTab("📊 Rapports", reportsPanel);

        setContentPane(tabbedPane);
    }

    private JPanel createMemberPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(GRIS_CLAIR);

        // --- EN-TÊTE ---
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- CONTENU CENTRAL ---
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(GRIS_CLAIR);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Panneau de gauche : formulaire
        JPanel formPanel = createFormPanel();
        contentPanel.add(formPanel, BorderLayout.WEST);

        // Panneau de droite : tableau + recherche
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // --- BARRE DE PROGRESSION ---
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(0, 25));
        progressBar.setForeground(BLEU_ACCENT);
        progressBar.setVisible(false);
        mainPanel.add(progressBar, BorderLayout.SOUTH);

        return mainPanel;
    }

    /**
     * Crée le panneau d'en-tête avec le titre de l'application.
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BLEU_NUIT);
        panel.setPreferredSize(new Dimension(0, 60));
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 12));

        JLabel title = new JLabel("🏋️ AS Douan - Gestion de Salle de Sport");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        panel.add(title);

        return panel;
    }

    /**
     * Crée le panneau du formulaire d'inscription/modification.
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setBackground(BLANC_CASSE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Titre du formulaire
        JLabel formTitle = new JLabel("📋 Formulaire Membre");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(BLEU_NUIT);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(formTitle);
        panel.add(Box.createVerticalStrut(15));

        // Licence (auto-générée)
        panel.add(createLabel("Numéro de Licence :"));
        lblLicence = new JLabel(dao.generateLicenceNumber());
        lblLicence.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblLicence.setForeground(BLEU_ACCENT);
        lblLicence.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblLicence);
        panel.add(Box.createVerticalStrut(10));

        // Nom
        panel.add(createLabel("Nom :"));
        txtNom = createTextField();
        panel.add(txtNom);
        panel.add(Box.createVerticalStrut(10));

        // Prénom
        panel.add(createLabel("Prénom :"));
        txtPrenom = createTextField();
        panel.add(txtPrenom);
        panel.add(Box.createVerticalStrut(10));

        // Téléphone
        panel.add(createLabel("Téléphone :"));
        txtTelephone = createTextField();
        panel.add(txtTelephone);
        panel.add(Box.createVerticalStrut(10));

        // Mensualité
        panel.add(createLabel("Mensualité (DH) :"));
        txtMensualite = createTextField();
        panel.add(txtMensualite);
        panel.add(Box.createVerticalStrut(10));

        // Photo
        panel.add(createLabel("Photo :"));
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        photoPanel.setBackground(BLANC_CASSE);
        photoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoPanel.setMaximumSize(new Dimension(340, 40));

        JButton btnPhoto = createStyledButton("📷 Choisir", BLEU_ACCENT);
        btnPhoto.setPreferredSize(new Dimension(120, 30));
        btnPhoto.addActionListener(e -> choosePhoto());
        photoPanel.add(btnPhoto);

        lblPhoto = new JLabel("  Aucune photo");
        lblPhoto.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        photoPanel.add(lblPhoto);
        panel.add(photoPanel);
        panel.add(Box.createVerticalStrut(5));

        // Aperçu photo
        lblPhotoPreview = new JLabel();
        lblPhotoPreview.setPreferredSize(new Dimension(80, 80));
        lblPhotoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPhotoPreview.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(lblPhotoPreview);
        panel.add(Box.createVerticalStrut(15));

        // Boutons d'action
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonsPanel.setBackground(BLANC_CASSE);
        buttonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonsPanel.setMaximumSize(new Dimension(340, 80));

        JButton btnAjouter = createStyledButton("➕ Ajouter", VERT);
        btnAjouter.addActionListener(e -> addMember());

        JButton btnModifier = createStyledButton("✏️ Modifier", ORANGE);
        btnModifier.addActionListener(e -> updateMember());

        JButton btnSupprimer = createStyledButton("🗑️ Supprimer", ROUGE);
        btnSupprimer.addActionListener(e -> deleteMember());

        JButton btnReset = createStyledButton("🔄 Réinitialiser", BLEU_NUIT);
        btnReset.addActionListener(e -> resetForm());

        buttonsPanel.add(btnAjouter);
        buttonsPanel.add(btnModifier);
        buttonsPanel.add(btnSupprimer);
        buttonsPanel.add(btnReset);
        panel.add(buttonsPanel);

        return panel;
    }

    /**
     * Crée le panneau contenant la barre de recherche et le tableau.
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BLANC_CASSE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Barre de recherche
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(BLANC_CASSE);

        JLabel searchLabel = new JLabel("🔍 Rechercher :");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchPanel.add(searchLabel, BorderLayout.WEST);

        txtRecherche = new JTextField();
        txtRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRecherche.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BLEU_ACCENT),
            new EmptyBorder(5, 8, 5, 8)
        ));
        // Recherche en temps réel à chaque frappe
        txtRecherche.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchMembers();
            }
        });
        searchPanel.add(txtRecherche, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Tableau des membres
        String[] columns = {"ID", "Licence", "Nom", "Prénom", "Téléphone", "Mensualité", "Date Inscription"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Empêcher l'édition directe dans le tableau
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setSelectionBackground(BLEU_ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));

        // En-tête du tableau
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(BLEU_NUIT);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 35));

        // Centrer le texte dans les cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Cacher la colonne ID (mais garder les données)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        // Clic sur une ligne pour remplir le formulaire
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Compteur de membres
        JLabel countLabel = new JLabel("  Total des membres affiché dans le tableau ci-dessus");
        countLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        countLabel.setForeground(new Color(150, 150, 150));
        panel.add(countLabel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(BLEU_NUIT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(340, 32));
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
        // Effet hover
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

    // ==================== ACTIONS ====================

    /**
     * Ouvre un sélecteur de fichier pour choisir une photo.
     */
    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            photoPath = file.getAbsolutePath();
            lblPhoto.setText("  " + file.getName());
            // Afficher l'aperçu
            ImageIcon icon = new ImageIcon(new ImageIcon(photoPath).getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH));
            lblPhotoPreview.setIcon(icon);
        }
    }

    /**
     * Ajoute un nouveau membre avec barre de progression.
     */
    private void addMember() {
        if (!validateForm()) return;

        Member m = new Member();
        m.setLicenceNumber(lblLicence.getText());
        m.setNom(txtNom.getText().trim());
        m.setPrenom(txtPrenom.getText().trim());
        m.setTelephone(txtTelephone.getText().trim());
        m.setMensualite(Double.parseDouble(txtMensualite.getText().trim()));
        m.setPhoto(photoPath);
        m.setDateInscription(LocalDate.now().toString());

        // Afficher la barre de progression
        showProgress(() -> {
            if (dao.addMember(m)) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Membre ajouté avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    buildDaoErrorMessage("Erreur lors de l'ajout."),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    /**
     * Met à jour le membre sélectionné.
     */
    private void updateMember() {
        if (selectedMemberId == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ Sélectionnez un membre dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        Member m = new Member();
        m.setId(selectedMemberId);
        m.setNom(txtNom.getText().trim());
        m.setPrenom(txtPrenom.getText().trim());
        m.setTelephone(txtTelephone.getText().trim());
        m.setMensualite(Double.parseDouble(txtMensualite.getText().trim()));
        m.setPhoto(photoPath);
        m.setDateInscription(LocalDate.now().toString());

        showProgress(() -> {
            if (dao.updateMember(m)) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Membre modifié avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    buildDaoErrorMessage("Erreur lors de la modification."),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    /**
     * Supprime le membre sélectionné après confirmation.
     */
    private void deleteMember() {
        if (selectedMemberId == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ Sélectionnez un membre dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(this), "Voulez-vous vraiment supprimer ce membre ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            showProgress(() -> {
                if (dao.deleteMember(selectedMemberId)) {
                    JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "✅ Membre supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    resetForm();
                    loadTableData();
                } else {
                    JOptionPane.showMessageDialog(
                        SwingUtilities.getWindowAncestor(this),
                        buildDaoErrorMessage("Erreur lors de la suppression."),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            });
        }
    }

    private String buildDaoErrorMessage(String fallback) {
        String details = dao.getLastError();
        if (details == null || details.trim().isEmpty()) {
            return "❌ " + fallback;
        }
        return "❌ " + fallback + "\n\nDétail technique:\n" + details;
    }

    /**
     * Recherche les membres en temps réel.
     */
    private void searchMembers() {
        String keyword = txtRecherche.getText().trim();
        List<Member> members = keyword.isEmpty() ? dao.getAllMembers() : dao.searchMembers(keyword);
        populateTable(members);
    }

    /**
     * Charge tous les membres dans le tableau.
     */
    private void loadTableData() {
        populateTable(dao.getAllMembers());
    }

    /**
     * Remplit le tableau avec une liste de membres.
     */
    private void populateTable(List<Member> members) {
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getLicenceNumber(), m.getNom(), m.getPrenom(),
                m.getTelephone(), m.getMensualite() + " DH", m.getDateInscription()
            });
        }
    }

    /**
     * Remplit le formulaire avec les données de la ligne sélectionnée.
     */
    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedMemberId = (int) tableModel.getValueAt(row, 0);
            lblLicence.setText(tableModel.getValueAt(row, 1).toString());
            txtNom.setText(tableModel.getValueAt(row, 2).toString());
            txtPrenom.setText(tableModel.getValueAt(row, 3).toString());
            txtTelephone.setText(tableModel.getValueAt(row, 4).toString());
            String mensStr = tableModel.getValueAt(row, 5).toString().replace(" DH", "");
            txtMensualite.setText(mensStr);
        }
    }

    /**
     * Réinitialise tous les champs du formulaire.
     */
    private void resetForm() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtTelephone.setText("");
        txtMensualite.setText("");
        photoPath = "";
        lblPhoto.setText("  Aucune photo");
        lblPhotoPreview.setIcon(null);
        lblLicence.setText(dao.generateLicenceNumber());
        selectedMemberId = -1;
        table.clearSelection();
    }

    /**
     * Valide les champs obligatoires du formulaire.
     */
    private boolean validateForm() {
        if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty()
                || txtTelephone.getText().trim().isEmpty() || txtMensualite.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ Veuillez remplir tous les champs.", "Champs manquants", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtMensualite.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "⚠️ La mensualité doit être un nombre.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * Affiche une barre de progression simulée pendant une opération.
     */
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
