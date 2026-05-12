import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import controller.GestAuthentification;
import database.ConnectionBDD;
import database.InitialisationBDD;
import view.LoginFrame;

public class Main {

    /** Couleurs identiques à la sidebar de GarageFrame */
    private static final Color SIDEBAR_BG = new Color(30, 30, 35);
    private static final Color SIDEBAR_HOVER = new Color(50, 50, 60);
    private static final Color SIDEBAR_ACTIVE = new Color(138, 43, 226);
    private static final Color TEXT_COLOR = new Color(220, 240, 245);

    private static void appliquerThemeDialogues() {

        // --- Fond et texte du panneau du message ---
        UIManager.put("OptionPane.background", SIDEBAR_BG);
        UIManager.put("Panel.background", SIDEBAR_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
        UIManager.put("OptionPane.titleForeground", TEXT_COLOR);
        UIManager.put("Button.background", SIDEBAR_HOVER);
        UIManager.put("Button.foreground", TEXT_COLOR);
        UIManager.put("Button.select", SIDEBAR_ACTIVE);
        UIManager.put("Button.focus", SIDEBAR_ACTIVE);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 16, 8, 16));
        UIManager.put("Button.font", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("TextField.background", SIDEBAR_HOVER);
        UIManager.put("TextField.foreground", TEXT_COLOR);
        UIManager.put("TextField.caretForeground", TEXT_COLOR);
        UIManager.put("TextField.border",
                BorderFactory.createLineBorder(SIDEBAR_ACTIVE, 1));
        UIManager.put("Label.foreground", TEXT_COLOR);

    }

    public static void main(String[] args) {
        appliquerThemeDialogues();

        // Ici on initialise la bd
        InitialisationBDD.initialiser();

        SwingUtilities.invokeLater(() -> {
            GestAuthentification auth = new GestAuthentification();
            LoginFrame login = new LoginFrame(auth);
            login.setVisible(true);
        });
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            ConnectionBDD.fermer();
        }));
    }
}