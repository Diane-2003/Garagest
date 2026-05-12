package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InitialisationBDD {

    // ici on va creer nos tables; on utilise le create if not existe pour creer la table si elle n'existe
    // pas dans la bdd
    public static void initialiser() {
        try (Connection conn = ConnectionBDD.getConnection();
                Statement stmt = conn.createStatement()) {

            // Table voitures
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS voitures (" +
                            "  id              INT AUTO_INCREMENT PRIMARY KEY," +
                            "  marque          VARCHAR(100) NOT NULL," +
                            "  modele          VARCHAR(100) NOT NULL," +
                            "  immatriculation VARCHAR(20)  NOT NULL UNIQUE," +
                            "  annee           INT          NOT NULL," +
                            "  statut          VARCHAR(20)  NOT NULL DEFAULT 'DISPONIBLE'" +
                            ")");

            // Table clients
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS clients (" +
                            "  id     INT AUTO_INCREMENT PRIMARY KEY," +
                            "  nom    VARCHAR(100) NOT NULL," +
                            "  prenom VARCHAR(100) NOT NULL," +
                            "  type   VARCHAR(20)  NOT NULL DEFAULT 'STANDARD'" +
                            ")");

            // Table réparations
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS reparations (" +
                            "  id               INT AUTO_INCREMENT PRIMARY KEY," +
                            "  voiture_id        INT  NOT NULL," +
                            "  client_id         INT  NOT NULL," +
                            "  date_depot        DATE NOT NULL," +
                            "  date_recuperation DATE," +
                            "  FOREIGN KEY (voiture_id) REFERENCES voitures(id)," +
                            "  FOREIGN KEY (client_id)  REFERENCES clients(id)" +
                            ")");

            // Table utilisateurs
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS utilisateurs (" +
                            "  id              INT AUTO_INCREMENT PRIMARY KEY," +
                            "  nom_utilisateur  VARCHAR(100) NOT NULL UNIQUE," +
                            "  mot_de_passe    VARCHAR(255) NOT NULL," +
                            "  role            VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYE'" +
                            ")");

            // Insertion du compte admin par défaut s'il n'existe pas encore
            stmt.executeUpdate(
                    "INSERT IGNORE INTO utilisateurs " +
                            "(nom_utilisateur, mot_de_passe, role) " +
                            "VALUES ('Djomo', 'apoussie123', 'ADMIN')");

            System.out.println("Base de données initialisée avec succès.");

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'initialisation BDD : " + e.getMessage());
        }
    }
}