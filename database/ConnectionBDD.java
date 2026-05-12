package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionBDD {

    private static final String URL      = "jdbc:mysql://localhost:3306/garage_db"
                                         + "?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "";
    private static Connection instance = null;
    private ConnectionBDD() {}

    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                // Chargement du driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion MySQL établie avec succes.");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Driver MySQL introuvable. Vérifiez que mysql-connector-j est dans le classpath.\n"
                    + e.getMessage());
            }
        }
        return instance;
    }

    public static void fermer() {
        try {
            if (instance != null && !instance.isClosed()) {
                instance.close();
                System.out.println("Connexion MySQL fermée.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur fermeture connexion : " + e.getMessage());
        }
    }
}