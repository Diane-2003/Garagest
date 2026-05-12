package view;

import controller.GestAuthentification;
import model.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

//interface pour le login du user
public class LoginFrame extends JFrame {

    private final GestAuthentification auth;

    private JTextField fieldLogin;
    private JPasswordField fieldPassword;

    public LoginFrame(GestAuthentification auth) {
        super("GaraGest — Connexion");
        this.auth = auth;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(30, 40, 55));
        main.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Titre
        JLabel lblTitre = new JLabel("GaraGest", SwingConstants.CENTER);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitre.setForeground(Color.WHITE);
        lblTitre.setBorder(new EmptyBorder(0, 0, 24, 0));
        main.add(lblTitre, BorderLayout.NORTH);

        // Formulaire
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setOpaque(false);

        fieldLogin = new JTextField();
        fieldPassword = new JPasswordField();

        styleField(fieldLogin);
        styleField(fieldPassword);

        JLabel lblLogin = new JLabel("Nom d'utilisateur");
        JLabel lblPass = new JLabel("Mot de passe");
        lblLogin.setForeground(new Color(255, 255, 255));
        lblPass.setForeground(new Color(255, 255, 255));
        lblLogin.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPass.setFont(new Font("SansSerif", Font.PLAIN, 12));

        form.add(lblLogin);
        form.add(fieldLogin);
        form.add(lblPass);
        form.add(fieldPassword);

        main.add(form, BorderLayout.CENTER);

        // Bouton connexion 
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnConnexion = new JButton("Se connecter");
        btnConnexion.setBackground(new Color(70, 130, 180));
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setFocusPainted(false);
        btnConnexion.setBorderPainted(false);
        btnConnexion.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnConnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConnexion.setPreferredSize(new Dimension(0, 40));

        bottom.add(btnConnexion, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);

        btnConnexion.addActionListener(e -> tenterConnexion());
        fieldPassword.addActionListener(e -> tenterConnexion());
    }

    private void tenterConnexion() {
        String login = fieldLogin.getText().trim();
        String mdp = new String(fieldPassword.getPassword());

        if (login.isEmpty() || mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Utilisateur u = auth.authentifier(login, mdp);

        if (u == null) {
            JOptionPane.showMessageDialog(this,
                    "Identifiants incorrects. Réessayez.", "Échec de connexion",
                    JOptionPane.ERROR_MESSAGE);
            fieldPassword.setText("");
            return;
        }

        // Si la Connexion est réussie on ouvre la fenêtre principale
        GarageFrame frame = new GarageFrame(u, auth);
        frame.setVisible(true);
        frame.completerInitialisation();

        dispose();
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(50, 65, 85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 115), 1),
                new EmptyBorder(0, 10, 0, 10)));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }
}