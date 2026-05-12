package view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.Garage;
import controller.GestAuthentification;
import model.*;

public class GarageFrame extends JFrame {

    private final Garage garage;
    private final Utilisateur utilisateurConnecte;
    private final GestAuthentification auth;

    private DefaultTableModel modelVoitures;
    private DefaultTableModel modelClients;
    private JTable tableVoitures;
    private JTable tableClients;

    private JPanel panelContenu;
    private CardLayout cardLayout;

   private static final Color SIDEBAR_BG = new Color(30, 30, 35);
    private static final Color SIDEBAR_HOVER = new Color(50, 50, 60);
    private static final Color SIDEBAR_ACTIVE = new Color(138, 43, 226);
    private static final Color TEXT_COLOR = new Color(220, 240, 245);

    public GarageFrame(Utilisateur utilisateur, GestAuthentification auth) {
        super("GaraGest — " + utilisateur.getNomUtilisateur()
                + " (" + utilisateur.getRole() + ")");
        this.utilisateurConnecte = utilisateur;
        this.auth = auth;
        this.garage = new Garage("Garage Apoussie Diane",
                "Douala, Cameroun");
        garage.charger();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);

        // Sauvegarde automatique à la fermeture de la fenêtre
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                garage.sauvegarder();
            }
        });

        initTables();
        initUI();
    }

    public void completerInitialisation() {
        rafraichirTables();
    }

    // Initialise les modèles de tableaux vides
    private void initTables() {
        modelVoitures = new DefaultTableModel(
                new String[] { "Immatriculation", "Marque", "Modèle",
                        "Année", "Statut" },
                0);
        tableVoitures = new JTable(modelVoitures);
        tableVoitures.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        modelClients = new DefaultTableModel(
                new String[] { "ID", "Nom", "Prénom", "Type",
                        "Voitures confiées" },
                0);
        tableClients = new JTable(modelClients);
        tableClients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel lblTitre = new JLabel("GaraGest");
        lblTitre.setForeground(Color.WHITE);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitre.setBorder(new EmptyBorder(0, 0, 4, 0));
        sidebar.add(lblTitre);

        JLabel lblUser = new JLabel(utilisateurConnecte.getNomUtilisateur()
                + " · " + utilisateurConnecte.getRole());
        lblUser.setForeground(new Color(150, 180, 210));
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUser.setBorder(new EmptyBorder(0, 0, 24, 0));
        sidebar.add(lblUser);

        boolean isAdmin = utilisateurConnecte.getRole() == RoleUtilisateur.ADMIN;

        JButton btnDashboard = creerBoutonSidebar("📊  Dashboard");
        JButton btnVoitures  = creerBoutonSidebar("🚗  Voitures");
        JButton btnDepot     = creerBoutonSidebar("🔧  Garage");

        sidebar.add(btnDashboard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(btnVoitures);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // Bouton Clients visible uniquement pour l'ADMIN
        JButton btnClients = null;
        if (isAdmin) {
            btnClients = creerBoutonSidebar("\uD83D\uDC64  Clients");
            sidebar.add(btnClients);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        sidebar.add(btnDepot);

        // Bouton utilisateurs visible uniquement pour l'ADMIN
        JButton btnUsers = null;
        if (isAdmin) {
            btnUsers = creerBoutonSidebar("\uD83D\uDC65  Utilisateurs");
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
            sidebar.add(btnUsers);
        }

        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenu = new JPanel(cardLayout);

        // Panel Dashboard — reçoit le garage pour calculer les stats en mémoire
        // Le callback permet à l'employé d'aller directement au panel Dépôt
        PanelDashboard panelDashboard = new PanelDashboard(garage, isAdmin, () -> {
            cardLayout.show(panelContenu, "DEPOT");
            activerBouton(btnDepot, btnDashboard, btnVoitures);
        });

        // Panel Voitures
        JPanel panelVoitures = new JPanel(new BorderLayout(0, 10));
        panelVoitures.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnAddVoiture = new JButton("➕ Ajouter");
        btnAddVoiture.setBackground(new Color(50, 65, 85));
        btnAddVoiture.setForeground(new Color(220, 230, 240));
        btnAddVoiture.setFocusPainted(false);
        btnAddVoiture.setBorderPainted(false);
        btnAddVoiture.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnAddVoiture.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAddVoiture.setBorder(new EmptyBorder(8, 14, 8, 14));

        JButton btnEditVoiture = new JButton("✏️ Modifier");
        btnEditVoiture.setBackground(new Color(50, 65, 85));
        btnEditVoiture.setForeground(new Color(220, 230, 240));
        btnEditVoiture.setFocusPainted(false);
        btnEditVoiture.setBorderPainted(false);
        btnEditVoiture.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnEditVoiture.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEditVoiture.setBorder(new EmptyBorder(8, 14, 8, 14));

        JButton btnDelVoiture = new JButton("🗑️ Supprimer");
        btnDelVoiture.setBackground(new Color(50, 65, 85));
        btnDelVoiture.setForeground(new Color(220, 230, 240));
        btnDelVoiture.setFocusPainted(false);
        btnDelVoiture.setBorderPainted(false);
        btnDelVoiture.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnDelVoiture.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDelVoiture.setBorder(new EmptyBorder(8, 14, 8, 14));

        JButton btnAll = new JButton("🔄 Tout afficher");
        btnAll.setBackground(new Color(50, 65, 85));
        btnAll.setForeground(new Color(220, 230, 240));
        btnAll.setFocusPainted(false);
        btnAll.setBorderPainted(false);
        btnAll.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAll.setBorder(new EmptyBorder(8, 14, 8, 14));

        JButton btnDispo = new JButton("✅ Disponibles");
        btnDispo.setBackground(new Color(50, 65, 85));
        btnDispo.setForeground(new Color(220, 230, 240));
        btnDispo.setFocusPainted(false);
        btnDispo.setBorderPainted(false);
        btnDispo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnDispo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDispo.setBorder(new EmptyBorder(8, 14, 8, 14));

        // Ces boutons ne sont visibles que pour l'ADMIN
        btnAddVoiture.setVisible(isAdmin);
        btnEditVoiture.setVisible(isAdmin);
        btnDelVoiture.setVisible(isAdmin);

        JPanel northPanelV = new JPanel(new BorderLayout());
        northPanelV.add(titrePanel("Voitures"), BorderLayout.NORTH);

        JPanel btnPanelV = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        btnPanelV.setBorder(new EmptyBorder(4, 0, 6, 0));
        btnPanelV.add(btnAddVoiture);
        btnPanelV.add(btnEditVoiture);
        btnPanelV.add(btnDelVoiture);
        btnPanelV.add(btnAll);
        btnPanelV.add(btnDispo);
        northPanelV.add(btnPanelV, BorderLayout.SOUTH);

        panelVoitures.add(northPanelV, BorderLayout.NORTH);
        panelVoitures.add(new JScrollPane(tableVoitures), BorderLayout.CENTER);

        // Panel Clients (admin seulement)
        JPanel panelClients = null;
        JButton btnAddClient  = null;
        JButton btnEditClient = null;
        JButton btnDelClient  = null;

        if (isAdmin) {
            panelClients = new JPanel(new BorderLayout(0, 10));
            panelClients.setBorder(new EmptyBorder(20, 20, 20, 20));

            btnAddClient = new JButton("➕ Ajouter");
            btnAddClient.setBackground(new Color(50, 65, 85));
            btnAddClient.setForeground(new Color(220, 230, 240));
            btnAddClient.setFocusPainted(false);
            btnAddClient.setBorderPainted(false);
            btnAddClient.setFont(new Font("SansSerif", Font.PLAIN, 13));
            btnAddClient.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnAddClient.setBorder(new EmptyBorder(8, 14, 8, 14));

            btnEditClient = new JButton("✏️ Modifier");
            btnEditClient.setBackground(new Color(50, 65, 85));
            btnEditClient.setForeground(new Color(220, 230, 240));
            btnEditClient.setFocusPainted(false);
            btnEditClient.setBorderPainted(false);
            btnEditClient.setFont(new Font("SansSerif", Font.PLAIN, 13));
            btnEditClient.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnEditClient.setBorder(new EmptyBorder(8, 14, 8, 14));

            btnDelClient = new JButton("🗑️ Supprimer");
            btnDelClient.setBackground(new Color(50, 65, 85));
            btnDelClient.setForeground(new Color(220, 230, 240));
            btnDelClient.setFocusPainted(false);
            btnDelClient.setBorderPainted(false);
            btnDelClient.setFont(new Font("SansSerif", Font.PLAIN, 13));
            btnDelClient.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnDelClient.setBorder(new EmptyBorder(8, 14, 8, 14));

            JPanel northPanelC = new JPanel(new BorderLayout());
            northPanelC.add(titrePanel("Clients"), BorderLayout.NORTH);

            JPanel btnPanelC = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            btnPanelC.setBorder(new EmptyBorder(4, 0, 6, 0));
            btnPanelC.add(btnAddClient);
            btnPanelC.add(btnEditClient);
            btnPanelC.add(btnDelClient);
            northPanelC.add(btnPanelC, BorderLayout.SOUTH);

            panelClients.add(northPanelC, BorderLayout.NORTH);
            panelClients.add(new JScrollPane(tableClients), BorderLayout.CENTER);
        }

        // Panel Garage (dépôt / récupération) — accessible à tous
        JPanel panelOps = new PanelDepotRecuperation(garage,
                this::rafraichirTables);

        // Enregistrement des panels dans le CardLayout
        panelContenu.add(panelDashboard, "DASHBOARD");
        panelContenu.add(panelVoitures, "VOITURES");
        if (isAdmin) panelContenu.add(panelClients, "CLIENTS");
        panelContenu.add(panelOps, "DEPOT");

        // Panel utilisateurs uniquement pour l'ADMIN
        if (isAdmin) {
            JPanel panelUsers = new PanelGestUtilisateurs(auth);
            panelContenu.add(panelUsers, "USERS");
        }

        add(panelContenu, BorderLayout.CENTER);

        final JButton finalBtnUsers   = btnUsers;
        final JButton finalBtnClients = btnClients;
        final JButton finalBtnAddClient  = btnAddClient;
        final JButton finalBtnEditClient = btnEditClient;
        final JButton finalBtnDelClient  = btnDelClient;

        // Dashboard : on rafraîchit les stats avant d'afficher le panel
        btnDashboard.addActionListener(e -> {
            panelDashboard.rafraichir();
            cardLayout.show(panelContenu, "DASHBOARD");
            if (isAdmin)
                activerBouton(btnDashboard, btnVoitures, finalBtnClients,
                        btnDepot, finalBtnUsers);
            else
                activerBouton(btnDashboard, btnVoitures, btnDepot);
        });

        btnVoitures.addActionListener(e -> {
            cardLayout.show(panelContenu, "VOITURES");
            if (isAdmin)
                activerBouton(btnVoitures, btnDashboard, finalBtnClients,
                        btnDepot, finalBtnUsers);
            else
                activerBouton(btnVoitures, btnDashboard, btnDepot);
        });

        if (isAdmin && finalBtnClients != null) {
            finalBtnClients.addActionListener(e -> {
                cardLayout.show(panelContenu, "CLIENTS");
                activerBouton(finalBtnClients, btnDashboard, btnVoitures,
                        btnDepot, finalBtnUsers);
            });
        }

        btnDepot.addActionListener(e -> {
            cardLayout.show(panelContenu, "DEPOT");
            if (isAdmin)
                activerBouton(btnDepot, btnDashboard, btnVoitures,
                        finalBtnClients, finalBtnUsers);
            else
                activerBouton(btnDepot, btnDashboard, btnVoitures);
        });

        if (isAdmin && finalBtnUsers != null) {
            finalBtnUsers.addActionListener(e -> {
                cardLayout.show(panelContenu, "USERS");
                activerBouton(finalBtnUsers, btnDashboard, btnVoitures,
                        finalBtnClients, btnDepot);
            });
        }

        btnAddVoiture.addActionListener(e -> ajouterVoitureDialogue());
        btnEditVoiture.addActionListener(e -> modifierVoitureDialogue());
        btnDelVoiture.addActionListener(e -> supprimerVoitureDialogue());
        btnDispo.addActionListener(e -> afficherVoituresDispo());
        btnAll.addActionListener(e -> rafraichirTables());

        if (isAdmin) {
            finalBtnAddClient.addActionListener(e -> ajouterClientDialogue());
            finalBtnEditClient.addActionListener(e -> modifierClientDialogue());
            finalBtnDelClient.addActionListener(e -> supprimerClientDialogue());
        }

        // Dashboard affiché par défaut au lancement
        cardLayout.show(panelContenu, "DASHBOARD");
        if (isAdmin)
            activerBouton(btnDashboard, btnVoitures, finalBtnClients,
                    btnDepot, finalBtnUsers);
        else
            activerBouton(btnDashboard, btnVoitures, btnDepot);
    }

    private JButton creerBoutonSidebar(String texte) {
        JButton btn = new JButton(texte);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(SIDEBAR_HOVER);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 15, 10, 10));
        return btn;
    }

    // Met le bouton actif en surbrillance et remet les autres en état normal
    private void activerBouton(JButton actif, JButton... autres) {
        actif.setBackground(SIDEBAR_ACTIVE);
        actif.setForeground(Color.WHITE);
        for (JButton btn : autres) {
            if (btn == null) continue;
            btn.setBackground(SIDEBAR_HOVER);
            btn.setForeground(TEXT_COLOR);
        }
    }

    private JLabel titrePanel(String titre) {
        JLabel lbl = new JLabel(titre);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        lbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        return lbl;
    }

    // Formulaire pour ajouter une nouvelle voiture
    private void ajouterVoitureDialogue() {
        JTextField fieldImmat = new JTextField(12);
        JTextField fieldMarque = new JTextField(12);
        JTextField fieldModele = new JTextField(12);
        JTextField fieldAnnee = new JTextField(6);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("Immatriculation :"));
        panel.add(fieldImmat);
        panel.add(new JLabel("Marque :"));
        panel.add(fieldMarque);
        panel.add(new JLabel("Modèle :"));
        panel.add(fieldModele);
        panel.add(new JLabel("Année :"));
        panel.add(fieldAnnee);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Nouvelle voiture", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            String immat = fieldImmat.getText().trim();
            String marque = fieldMarque.getText().trim();
            String modele = fieldModele.getText().trim();
            int annee = Integer.parseInt(fieldAnnee.getText().trim());

            if (immat.isEmpty() || marque.isEmpty() || modele.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tous les champs sont obligatoires.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            garage.ajouterVoiture(new Voiture(marque, modele, immat, annee));
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Voiture ajoutée avec succès.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "L'année doit être un nombre entier.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Formulaire pré-rempli pour modifier une voiture sélectionnée
    private void modifierVoitureDialogue() {
        int ligne = tableVoitures.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez d'abord une voiture dans le tableau.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String immat = (String) modelVoitures.getValueAt(ligne, 0);
        Voiture v = garage.getVoitureParImmat(immat);

        JTextField fieldMarque = new JTextField(v.getMarque(), 12);
        JTextField fieldModele = new JTextField(v.getModele(), 12);
        JTextField fieldAnnee = new JTextField(
                String.valueOf(v.getAnnee()), 6);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("Immatriculation :"));
        panel.add(new JLabel(immat + "  (non modifiable)"));
        panel.add(new JLabel("Marque :"));
        panel.add(fieldMarque);
        panel.add(new JLabel("Modèle :"));
        panel.add(fieldModele);
        panel.add(new JLabel("Année :"));
        panel.add(fieldAnnee);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Modifier la voiture", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            garage.modifierVoiture(immat,
                    fieldMarque.getText().trim(),
                    fieldModele.getText().trim(),
                    Integer.parseInt(fieldAnnee.getText().trim()));
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Voiture modifiée avec succès.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "L'année doit être un nombre entier.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Suppression de la voiture sélectionnée après confirmation
    private void supprimerVoitureDialogue() {
        int ligne = tableVoitures.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez d'abord une voiture dans le tableau.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String immat = (String) modelVoitures.getValueAt(ligne, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression de la voiture " + immat + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            garage.supprimerVoiture(immat);
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Voiture supprimée avec succès.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Formulaire pour ajouter un nouveau client (Standard ou VIP)
    private void ajouterClientDialogue() {
        JTextField fieldNom = new JTextField(12);
        JTextField fieldPrenom = new JTextField(12);
        JComboBox<String> comboType = new JComboBox<>(
                new String[] { "Standard (max 2)", "VIP (max 5)" });

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("Nom :"));
        panel.add(fieldNom);
        panel.add(new JLabel("Prénom :"));
        panel.add(fieldPrenom);
        panel.add(new JLabel("Type :"));
        panel.add(comboType);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Ajouter un client", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            String nom = fieldNom.getText().trim();
            String prenom = fieldPrenom.getText().trim();
            String choix = (String) comboType.getSelectedItem();

            if (nom.isEmpty() || prenom.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tous les champs sont obligatoires.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Création polymorphique selon le choix dans le combobox
            Client client = choix.startsWith("VIP")
                    ? new ClientVip(nom, prenom)
                    : new ClientStandard(nom, prenom);

            garage.ajouterClient(client);
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Client ajouté avec succès.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Formulaire pré-rempli pour modifier un client sélectionné
    private void modifierClientDialogue() {
        int ligne = tableClients.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez d'abord un client dans le tableau.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelClients.getValueAt(ligne, 0);
        String nom = (String) modelClients.getValueAt(ligne, 1);
        String prenom = (String) modelClients.getValueAt(ligne, 2);
        String type = (String) modelClients.getValueAt(ligne, 3);

        JTextField fieldNom = new JTextField(nom, 12);
        JTextField fieldPrenom = new JTextField(prenom, 12);
        JComboBox<String> comboType = new JComboBox<>(
                new String[] { "STANDARD", "VIP" });
        comboType.setSelectedItem(type);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("ID :"));
        panel.add(new JLabel(id + "  (non modifiable)"));
        panel.add(new JLabel("Nom :"));
        panel.add(fieldNom);
        panel.add(new JLabel("Prénom :"));
        panel.add(fieldPrenom);
        panel.add(new JLabel("Type :"));
        panel.add(comboType);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Modifier le client", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            garage.modifierClient(id,
                    fieldNom.getText().trim(),
                    fieldPrenom.getText().trim(),
                    (String) comboType.getSelectedItem());
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Client modifié avec succès.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Suppression du client sélectionné après confirmation
    private void supprimerClientDialogue() {
        int ligne = tableClients.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez d'abord un client dans le tableau.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelClients.getValueAt(ligne, 0);
        String nom = modelClients.getValueAt(ligne, 1)
                + " " + modelClients.getValueAt(ligne, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression du client " + nom + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            garage.supprimerClient(id);
            rafraichirTables();
            JOptionPane.showMessageDialog(this, "Client supprimé avec succès.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Filtre le tableau pour n'afficher que les voitures disponibles
    private void afficherVoituresDispo() {
        modelVoitures.setRowCount(0);
        for (Voiture v : garage.getVoituresDisponibles()) {
            modelVoitures.addRow(new Object[] {
                    v.getImmatriculation(), v.getMarque(),
                    v.getModele(), v.getAnnee(), v.getStatut()
            });
        }
    }

    // Recharge les deux tableaux depuis les données actuelles du garage
    public void rafraichirTables() {
        modelVoitures.setRowCount(0);
        for (Voiture v : garage.getToutesVoitures()) {
            modelVoitures.addRow(new Object[] {
                    v.getImmatriculation(), v.getMarque(),
                    v.getModele(), v.getAnnee(), v.getStatut()
            });
        }

        modelClients.setRowCount(0);
        for (Client c : garage.getClients()) {
            modelClients.addRow(new Object[] {
                    c.getId(), c.getNom(), c.getPrenom(),
                    c.getType(), c.getVoituresConfiees().size()
            });
        }
    }
}