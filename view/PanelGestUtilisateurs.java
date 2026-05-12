package view;

import controller.GestAuthentification;
import model.RoleUtilisateur;
import model.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

//Panel de gestion des utilisateurs, accessible uniquement par l'ADMIN.
//Permet d'ajouter et de supprimer des comptes utilisateurs.

public class PanelGestUtilisateurs extends JPanel {

    private final GestAuthentification auth;
    private DefaultTableModel modelUsers;
    private JTable tableUsers;

    public PanelGestUtilisateurs(GestAuthentification auth) {
        this.auth = auth;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(construireEntete(), BorderLayout.NORTH);

        // Tableau
        modelUsers = new DefaultTableModel(
                new String[] { "ID", "Nom d'utilisateur", "Rôle" }, 0);
        tableUsers = new JTable(modelUsers);
        tableUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tableUsers), BorderLayout.CENTER);

        rafraichirTable();
    }

    private JPanel construireEntete() {
        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);

        // Titre
        JLabel titre = new JLabel("Gestion des utilisateurs");
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setBorder(new EmptyBorder(0, 0, 8, 0));
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        entete.add(titre);

        JPanel ligneBoutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ligneBoutons.setOpaque(false);
        ligneBoutons.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAjouter = creerBouton("➕  Ajouter");
        JButton btnSupprimer = creerBouton("🗑️  Supprimer");

        ligneBoutons.add(btnAjouter);
        ligneBoutons.add(btnSupprimer);
        entete.add(ligneBoutons);

        entete.add(Box.createRigidArea(new Dimension(0, 10)));

        btnAjouter.addActionListener(e -> ajouterUtilisateurDialogue());
        btnSupprimer.addActionListener(e -> supprimerUtilisateurDialogue());

        return entete;
    }

    private JButton creerBouton(String texte) {
        JButton btn = new JButton(texte);
        btn.setBackground(new Color(50, 65, 85));
        btn.setForeground(new Color(220, 230, 240));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private void ajouterUtilisateurDialogue() {
        JTextField fieldNom = new JTextField(12);
        JPasswordField fieldMdp = new JPasswordField(12);
        JComboBox<RoleUtilisateur> comboRole = new JComboBox<>(RoleUtilisateur.values());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("Nom d'utilisateur :"));
        panel.add(fieldNom);
        panel.add(new JLabel("Mot de passe :"));
        panel.add(fieldMdp);
        panel.add(new JLabel("Rôle :"));
        panel.add(comboRole);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Nouvel utilisateur", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            String nom = fieldNom.getText().trim();
            String mdp = new String(fieldMdp.getPassword());

            if (nom.isEmpty() || mdp.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tous les champs sont obligatoires.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            auth.ajouterUtilisateur(nom, mdp,
                    (RoleUtilisateur) comboRole.getSelectedItem());
            rafraichirTable();
            JOptionPane.showMessageDialog(this,
                    "Utilisateur ajouté avec succès.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur d'ajout", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerUtilisateurDialogue() {
        int ligne = tableUsers.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez d'abord un utilisateur.", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelUsers.getValueAt(ligne, 0);
        String nom = (String) modelUsers.getValueAt(ligne, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression de l'utilisateur " + nom + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            auth.supprimerUtilisateur(id);
            rafraichirTable();
            JOptionPane.showMessageDialog(this,
                    "Utilisateur supprimé avec succès.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rafraichirTable() {
        modelUsers.setRowCount(0);
        for (Utilisateur u : auth.getUtilisateurs()) {
            modelUsers.addRow(new Object[] {
                    u.getId(), u.getNomUtilisateur(), u.getRole()
            });
        }
    }
}
