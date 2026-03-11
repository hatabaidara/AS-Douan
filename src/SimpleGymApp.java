import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class SimpleGymApp extends JFrame {
    private static final String APP_USER = getEnvOrDefault("AS_DOUAN_APP_USER", "admin");
    private static final String APP_PASSWORD = getEnvOrDefault("AS_DOUAN_APP_PASSWORD", "Admin@2026");
    private static final String LIST_PASSWORD = getEnvOrDefault("AS_DOUAN_LIST_PASSWORD", "Liste@2026");

    private final JTextField txtNom = new JTextField();
    private final JTextField txtPrenom = new JTextField();
    private final JTextField txtTelephone = new JTextField();
    private final JTextField txtMatricule = new JTextField();
    private final JTextField txtRecherche = new JTextField();
    private final JTextField txtLoginUser = new JTextField();
    private final JPasswordField txtLoginPassword = new JPasswordField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Nom", "Prenom", "Telephone", "Matricule"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final SimpleMemberDAO dao = new SimpleMemberDAO();
    private final CardLayout screenLayout = new CardLayout();
    private final JPanel root = new JPanel(screenLayout);
    private JTabbedPane tabs;
    private boolean listUnlocked = false;
    private boolean bypassListGuard = false;

    public SimpleGymApp() {
        setTitle("Gestion des inscriptions - Salle de sport");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        root.add(buildLoginPanel(), "login");
        root.add(buildAppPanel(), "app");
        setContentPane(root);

        screenLayout.show(root, "login");
    }

    private JPanel buildLoginPanel() {
        JPanel container = new JPanel(new GridLayout(1, 3));
        container.setBackground(new Color(245, 247, 250));

        JPanel left = new JPanel();
        left.setOpaque(false);
        JPanel right = new JPanel();
        right.setOpaque(false);
        container.add(left);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 223)),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        JLabel title = new JLabel("Connexion");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        addLabeledField(card, "Utilisateur", txtLoginUser);
        addPasswordField(card, "Mot de passe", txtLoginPassword);
        txtLoginUser.setText(APP_USER);

        JButton btnLogin = new JButton("Se connecter");
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.setBackground(new Color(33, 115, 70));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> doLogin());
        card.add(Box.createVerticalStrut(10));
        card.add(btnLogin);

        JLabel note = new JLabel("L'onglet liste est protege par un mot de passe additionnel.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(new Color(110, 110, 110));
        note.setAlignmentX(LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(8));
        card.add(note);

        container.add(card);
        container.add(right);
        return container;
    }

    private JPanel buildAppPanel() {
        tabs = new JTabbedPane();
        tabs.addTab("Inscription", buildInscriptionPanel());
        tabs.addTab("Liste des membres", buildListePanel());

        ChangeListener guard = e -> {
            if (tabs.getSelectedIndex() == 1 && !listUnlocked && !bypassListGuard) {
                tabs.setSelectedIndex(0);
                requestListPassword();
            }
        };
        tabs.addChangeListener(guard);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(tabs, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildInscriptionPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 223)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(460, 0));

        JLabel title = new JLabel("Formulaire d'inscription membre");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        addLabeledField(card, "Nom", txtNom);
        addLabeledField(card, "Prenom", txtPrenom);
        addLabeledField(card, "Telephone", txtTelephone);
        addLabeledField(card, "Matricule / Licence", txtMatricule);

        card.add(Box.createVerticalStrut(14));
        JButton btnSave = new JButton("Enregistrer");
        btnSave.setBackground(new Color(33, 115, 70));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setAlignmentX(LEFT_ALIGNMENT);
        btnSave.addActionListener(e -> saveMember());
        card.add(btnSave);

        JPanel center = new JPanel(new GridLayout(1, 3));
        center.setOpaque(false);
        center.add(new JPanel());
        center.add(card);
        center.add(new JPanel());
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildListePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        JLabel lbl = new JLabel("Recherche (nom ou matricule)");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        top.add(lbl, BorderLayout.WEST);
        txtRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(txtRecherche, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Actualiser");
        refreshBtn.addActionListener(e -> refreshTable());
        top.add(refreshBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        txtRecherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applySearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearch();
            }
        });

        return panel;
    }

    private void addLabeledField(JPanel card, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lbl);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setAlignmentX(LEFT_ALIGNMENT);
        card.add(field);
        card.add(Box.createVerticalStrut(10));
    }

    private void addPasswordField(JPanel card, String label, JPasswordField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lbl);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setAlignmentX(LEFT_ALIGNMENT);
        card.add(field);
        card.add(Box.createVerticalStrut(10));
    }

    private void doLogin() {
        String user = txtLoginUser.getText().trim();
        String password = new String(txtLoginPassword.getPassword());
        if (!APP_USER.equals(user) || !APP_PASSWORD.equals(password)) {
            JOptionPane.showMessageDialog(this, "Identifiants invalides.", "Connexion", JOptionPane.ERROR_MESSAGE);
            return;
        }
        txtLoginPassword.setText("");
        refreshTable();
        screenLayout.show(root, "app");
    }

    private void requestListPassword() {
        JPasswordField pass = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(
            this,
            pass,
            "Mot de passe pour voir la liste",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        String entered = new String(pass.getPassword());
        if (!LIST_PASSWORD.equals(entered)) {
            JOptionPane.showMessageDialog(this, "Mot de passe liste incorrect.", "Acces refuse", JOptionPane.ERROR_MESSAGE);
            return;
        }
        listUnlocked = true;
        bypassListGuard = true;
        tabs.setSelectedIndex(1);
        bypassListGuard = false;
        refreshTable();
    }

    private void saveMember() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String telephone = txtTelephone.getText().trim();
        String matricule = txtMatricule.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty() || matricule.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SimpleMember member = new SimpleMember();
        member.setNom(nom);
        member.setPrenom(prenom);
        member.setTelephone(telephone);
        member.setMatricule(matricule);

        try {
            dao.add(member);
            clearForm();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Membre enregistre avec succes.", "Succes", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtTelephone.setText("");
        txtMatricule.setText("");
    }

    private void refreshTable() {
        fillTable(dao.listAll());
    }

    private void applySearch() {
        String q = txtRecherche.getText().trim();
        if (q.isEmpty()) {
            refreshTable();
            return;
        }
        fillTable(dao.searchByNomOrMatricule(q));
    }

    private void fillTable(List<SimpleMember> members) {
        tableModel.setRowCount(0);
        for (SimpleMember m : members) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getNom(), m.getPrenom(), m.getTelephone(), m.getMatricule()
            });
        }
    }

    private static String getEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> new SimpleGymApp().setVisible(true));
    }
}
