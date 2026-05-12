package database;

import model.Client;
import model.Voiture;

import java.sql.*;
import java.time.LocalDate;

public class ReparationDAO {
    public void enregistrerDepot(Client client, Voiture voiture) throws SQLException {
        String sql = "INSERT INTO reparations (voiture_id, client_id, date_depot) "
                   + "VALUES ("
                   + "  (SELECT id FROM voitures WHERE immatriculation=?),"
                   + "  ?,"
                   + "  ?"
                   + ")";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, voiture.getImmatriculation());
            ps.setInt   (2, client.getId());
            ps.setDate  (3, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        }
    }

    public void enregistrerRecuperation(Client client, Voiture voiture)
            throws SQLException {
        String sql = "UPDATE reparations SET date_recuperation=? "
                   + "WHERE client_id=? "
                   + "  AND voiture_id=(SELECT id FROM voitures WHERE immatriculation=?) "
                   + "  AND date_recuperation IS NULL";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate  (1, Date.valueOf(LocalDate.now()));
            ps.setInt   (2, client.getId());
            ps.setString(3, voiture.getImmatriculation());
            ps.executeUpdate();
        }
    }
}