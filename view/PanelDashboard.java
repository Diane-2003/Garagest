package view;

import controller.Garage;
import model.Client;
import model.ClientVip;
import model.Voiture;
import model.StatutVoiture;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelDashboard extends JPanel {

    private final Garage garage;
    private final boolean isAdmin;
    private final Runnable onAllerDepot; // callback navigation vers panel Dépôt (employé)

    private JLabel lblTotalVoitures;
    private JLabel lblEnReparation;
    private JLabel lblDisponibles;
    private JLabel lblTotalClients;

    private BarreProgression barreOccupation;
    private JLabel lblOccupationTexte;

    private BarreProgression barreStandard;
    private BarreProgression barreVip;
    private JLabel lblNbStandard;
    private JLabel lblNbVip;

    private DefaultTableModel modelReparations;

    public PanelDashboard(Garage garage, boolean isAdmin, Runnable onAllerDepot) {
        this.garage = garage;
        this.isAdmin = isAdmin;
        this.onAllerDepot = onAllerDepot;
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(construireEntete(), BorderLayout.NORTH);
        add(construireContenu(), BorderLayout.CENTER);

        rafraichir();
    }

    private JPanel construireEntete() {
        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);

        JLabel lblTitre = new JLabel("Tableau de bord");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitre.setBorder(new EmptyBorder(0, 0, 8, 0));
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        entete.add(lblTitre);

      if (isAdmin)
            // entete.add(btnActualiser);

        entete.add(Box.createRigidArea(new Dimension(0, 10)));

        return entete;
    }

    private JPanel construireContenu() {
        JPanel contenu = new JPanel(new BorderLayout(0, 12));

        int nbCartes = isAdmin ? 4 : 3;
        JPanel ligneCompteurs = new JPanel(new GridLayout(1, nbCartes, 12, 0));

        lblTotalVoitures = labelCompteur();
        lblEnReparation = labelCompteur();
        lblDisponibles = labelCompteur();
        lblTotalClients = labelCompteur();

        ligneCompteurs.add(carteCompteur("Total voitures",
                lblTotalVoitures, new Color(29, 158, 117)));
        ligneCompteurs.add(carteCompteur("En réparation",
                lblEnReparation, new Color(186, 117, 23)));
        ligneCompteurs.add(carteCompteur("Disponibles",
                lblDisponibles, new Color(99, 153, 34)));
        if (isAdmin)
            ligneCompteurs.add(carteCompteur("Total clients",
                    lblTotalClients, new Color(83, 74, 183)));

        contenu.add(ligneCompteurs, BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.add(construirePanelOccupation(), BorderLayout.NORTH);

        JPanel bas;
        if (isAdmin) {
            bas = new JPanel(new GridLayout(1, 2, 12, 0));
            bas.add(construirePanelReparations());
            bas.add(construirePanelRepartitionClients());
        } else {
            bas = new JPanel(new BorderLayout(0, 12));
            bas.add(construirePanelReparations(), BorderLayout.CENTER);
            bas.add(construirePanelActionsEmploye(), BorderLayout.EAST);
        }
        centre.add(bas, BorderLayout.CENTER);

        contenu.add(centre, BorderLayout.CENTER);
        return contenu;
    }

    private JPanel construirePanelOccupation() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel lblTitre = new JLabel("Taux d'occupation du garage");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(lblTitre, BorderLayout.NORTH);

        barreOccupation = new BarreProgression(new Color(186, 117, 23));
        barreOccupation.setPreferredSize(new Dimension(0, 22));
        panel.add(barreOccupation, BorderLayout.CENTER);

        lblOccupationTexte = new JLabel(" ");
        lblOccupationTexte.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblOccupationTexte.setForeground(new Color(100, 100, 100));
        panel.add(lblOccupationTexte, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel construirePanelReparations() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel lblTitre = new JLabel("Voitures en réparation");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(lblTitre, BorderLayout.NORTH);

        modelReparations = new DefaultTableModel(
                new String[] { "Immatriculation", "Marque", "Client" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(modelReparations);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private JPanel construirePanelRepartitionClients() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel lblTitre = new JLabel("Répartition des clients");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(lblTitre, BorderLayout.NORTH);

        JPanel corps = new JPanel(new GridLayout(4, 1, 0, 6));

        JLabel lStandard = new JLabel("Standard");
        lStandard.setFont(new Font("SansSerif", Font.PLAIN, 12));
        barreStandard = new BarreProgression(new Color(83, 74, 183));
        barreStandard.setPreferredSize(new Dimension(0, 18));
        lblNbStandard = new JLabel("0");
        lblNbStandard.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lVip = new JLabel("VIP");
        lVip.setFont(new Font("SansSerif", Font.PLAIN, 12));
        barreVip = new BarreProgression(new Color(29, 158, 117));
        barreVip.setPreferredSize(new Dimension(0, 18));
        lblNbVip = new JLabel("0");
        lblNbVip.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel ligneS = new JPanel(new BorderLayout(6, 0));
        ligneS.add(lStandard, BorderLayout.WEST);
        ligneS.add(barreStandard, BorderLayout.CENTER);
        ligneS.add(lblNbStandard, BorderLayout.EAST);

        JPanel ligneV = new JPanel(new BorderLayout(6, 0));
        ligneV.add(lVip, BorderLayout.WEST);
        ligneV.add(barreVip, BorderLayout.CENTER);
        ligneV.add(lblNbVip, BorderLayout.EAST);

        corps.add(lStandard);
        corps.add(ligneS);
        corps.add(lVip);
        corps.add(ligneV);

        panel.add(corps, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirePanelActionsEmploye() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel lblTitre = new JLabel("Actions rapides");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(lblTitre, BorderLayout.NORTH);

        JPanel corps = new JPanel(new GridLayout(3, 1, 0, 10));
        corps.setBorder(new EmptyBorder(8, 0, 0, 0));

        // Bouton Déposer un véhicule
        JButton btnDeposer = creerBoutonAction(
                "📥  Déposer un véhicule", new Color(186, 117, 23));
        btnDeposer.addActionListener(e -> {
            if (onAllerDepot != null)
                onAllerDepot.run();
        });

        // Bouton Récupérer un véhicule
        JButton btnRecuperer = creerBoutonAction(
                "📤  Récupérer un véhicule", new Color(29, 158, 117));
        btnRecuperer.addActionListener(e -> {
            if (onAllerDepot != null)
                onAllerDepot.run();
        });

        // Bouton Actualiser le dashboard
        JButton btnActualiser = creerBoutonAction(
                "🔄  Actualiser le dashboard", new Color(83, 74, 183));
        btnActualiser.addActionListener(e -> rafraichir());

        corps.add(btnDeposer);
        corps.add(btnRecuperer);
        corps.add(btnActualiser);

        panel.add(corps, BorderLayout.CENTER);
        return panel;
    }

    private JButton creerBoutonAction(String texte, Color couleur) {
        JButton btn = new JButton(texte);
        btn.setBackground(couleur);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        return btn;
    }

    public void rafraichir() {
        List<Voiture> voitures = garage.getToutesVoitures();
        List<Client> clients = garage.getClients();

        int totalV = voitures.size();
        int enRep = (int) voitures.stream()
                .filter(v -> v.getStatut() == StatutVoiture.EN_REPARATION)
                .count();
        int dispo = totalV - enRep;

        lblTotalVoitures.setText(String.valueOf(totalV));
        lblEnReparation.setText(String.valueOf(enRep));
        lblDisponibles.setText(String.valueOf(dispo));

        if (isAdmin) {
            int totalC = clients.size();
            int nbVip = (int) clients.stream()
                    .filter(c -> c instanceof ClientVip).count();
            int nbStd = totalC - nbVip;

            lblTotalClients.setText(String.valueOf(totalC));

            float tauxStd = totalC > 0 ? (float) nbStd / totalC : 0f;
            float tauxVip = totalC > 0 ? (float) nbVip / totalC : 0f;
            barreStandard.setValeur(tauxStd);
            barreVip.setValeur(tauxVip);
            lblNbStandard.setText(String.valueOf(nbStd));
            lblNbVip.setText(String.valueOf(nbVip));
        }

        float tauxOccupation = totalV > 0 ? (float) enRep / totalV : 0f;
        barreOccupation.setValeur(tauxOccupation);
        lblOccupationTexte.setText(enRep + " voiture(s) en réparation sur "
                + totalV + " au total — "
                + Math.round(tauxOccupation * 100) + "%");

        modelReparations.setRowCount(0);
        for (Voiture v : voitures) {
            if (v.getStatut() == StatutVoiture.EN_REPARATION) {
                String nomClient = clients.stream()
                        .filter(c -> c.getVoituresConfiees().contains(v))
                        .map(c -> c.getNom() + " " + c.getPrenom())
                        .findFirst().orElse("—");
                modelReparations.addRow(new Object[] {
                        v.getImmatriculation(), v.getMarque(), nomClient
                });
            }
        }
    }

    private JLabel labelCompteur() {
        JLabel lbl = new JLabel("--", SwingConstants.CENTER);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 34));
        return lbl;
    }

    private JPanel carteCompteur(String titre, JLabel lblValeur, Color couleur) {
        JPanel carte = new JPanel(new BorderLayout(0, 4));
        carte.setBackground(couleur);
        carte.setBorder(new EmptyBorder(16, 12, 16, 12));

        JLabel lblTitre = new JLabel(titre, SwingConstants.CENTER);
        lblTitre.setForeground(new Color(220, 240, 230));
        lblTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));

        carte.add(lblTitre, BorderLayout.NORTH);
        carte.add(lblValeur, BorderLayout.CENTER);
        return carte;
    }

    private static class BarreProgression extends JPanel {

        private float valeur = 0f;
        private final Color couleur;

        public BarreProgression(Color couleur) {
            this.couleur = couleur;
            setOpaque(false);
        }

        public void setValeur(float valeur) {
            this.valeur = Math.max(0f, Math.min(1f, valeur));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int r = h / 2;

            g2.setColor(new Color(200, 200, 200, 120));
            g2.fillRoundRect(0, 0, w, h, r, r);

            int largeurBarre = (int) (w * valeur);
            if (largeurBarre > 0) {
                g2.setColor(couleur);
                g2.fillRoundRect(0, 0, largeurBarre, h, r, r);
            }

            g2.dispose();
        }
    }
}