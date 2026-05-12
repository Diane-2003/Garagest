package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.Garage;
import model.*;

public class PanelDepotRecuperation extends JPanel {

    private final Garage garage;
    private DefaultTableModel modelConfiees;
    private JTable tableConfiees;

    public PanelDepotRecuperation(Garage garage, Runnable refreshCallback) {
        this.garage = garage;
        setLayout(new BorderLayout(10, 10));

        // Formulaires de recuperation et de depot de vehicule au garage
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 15, 15));
        panelForm.setPreferredSize(new Dimension(500, 150));
        panelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 2),
                "Dépôt / Récupération de véhicule"));

        JTextField txtId = new JTextField();
        JTextField txtImmat = new JTextField();
        JButton btnDeposer = new JButton("📥 Déposer");
        btnDeposer.setBackground(new Color(50, 65, 85));
        btnDeposer.setForeground(new Color(220, 230, 240));
        btnDeposer.setFocusPainted(false);
        btnDeposer.setBorderPainted(false);
        btnDeposer.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnDeposer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDeposer.setBorder(new EmptyBorder(8, 14, 8, 14));

        JButton btnRecuperer = new JButton("📤 Récupérer");
        btnRecuperer.setBackground(new Color(50, 65, 85));
        btnRecuperer.setForeground(new Color(220, 230, 240));
        btnRecuperer.setFocusPainted(false);
        btnRecuperer.setBorderPainted(false);
        btnRecuperer.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnRecuperer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRecuperer.setBorder(new EmptyBorder(8, 14, 8, 14));

        panelForm.add(new JLabel("ID client :"));
        panelForm.add(txtId);
        panelForm.add(new JLabel("Immatriculation :"));
        panelForm.add(txtImmat);
        panelForm.add(btnDeposer);
        panelForm.add(btnRecuperer);

        // ici comme je veux donner une dimension fixe a mon formulaire,
        // le vais le mettre dans un autre pannel que je nomme wrapper pour que celui ci
        // puisse prendre en consideration mes dimensions doonnees

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(panelForm);
        add(wrapper, BorderLayout.NORTH);

        // Tableau des voitures actuellement confiées ---
        modelConfiees = new DefaultTableModel(
                new String[] { "ID Client", "Nom", "Prénom", "Type", "Voitures confiées" }, 0);
        tableConfiees = new JTable(modelConfiees);
        add(new JScrollPane(tableConfiees), BorderLayout.CENTER);

        rafraichirTableConfiees();

        // code sur bouton deposer
        btnDeposer.addActionListener(e -> {
            try {
                String idStr = txtId.getText().trim();
                String immat = txtImmat.getText().trim();

                if (idStr.isEmpty() || immat.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Veuillez remplir les deux champs.", "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Client client = garage.getClientParId(Integer.parseInt(idStr));
                Voiture voiture = garage.getVoitureParImmat(immat);

                if (client == null)
                    throw new Exception("Client introuvable.");
                if (voiture == null)
                    throw new Exception("Véhicule introuvable.");

                garage.deposerVoiture(client, voiture);
                JOptionPane.showMessageDialog(this, "Véhicule déposé avec succès !");

                txtId.setText("");
                txtImmat.setText("");

                refreshCallback.run();
                rafraichirTableConfiees();
                garage.sauvegarder();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "L'ID doit être un nombre entier.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        // code du bouton recuperer
        btnRecuperer.addActionListener(e -> {
            try {
                String idStr = txtId.getText().trim();
                String immat = txtImmat.getText().trim();

                if (idStr.isEmpty() || immat.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Veuillez remplir les deux champs.", "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Client client = garage.getClientParId(Integer.parseInt(idStr));
                Voiture voiture = garage.getVoitureParImmat(immat);

                if (client == null)
                    throw new Exception("Client introuvable.");
                if (voiture == null)
                    throw new Exception("Véhicule introuvable.");

                garage.recupererVoiture(client, voiture);
                JOptionPane.showMessageDialog(this, "Véhicule récupéré avec succès !");

                txtId.setText("");
                txtImmat.setText("");

                refreshCallback.run();
                rafraichirTableConfiees();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "L'ID doit être un nombre entier.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Méthode pour rafraîchir automatiquement la table des voitures confiées
    private void rafraichirTableConfiees() {
        modelConfiees.setRowCount(0);
        for (Client c : garage.getClients()) {
            StringBuilder confiees = new StringBuilder();
            List<Voiture> list = c.getVoituresConfiees();
            for (int i = 0; i < list.size(); i++) {
                confiees.append(list.get(i).getImmatriculation());
                if (i < list.size() - 1)
                    confiees.append(", ");
            }
            modelConfiees.addRow(new Object[] {
                    c.getId(), c.getNom(), c.getPrenom(),
                    c.getType(), confiees.toString()
            });
        }
    }
}