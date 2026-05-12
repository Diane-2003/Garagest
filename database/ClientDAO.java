package database;

import model.Client;
import model.ClientStandard;
import model.ClientVip;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public void inserer(Client c) throws SQLException {
        String sql = "INSERT INTO clients (nom, prenom, type) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getType());
            ps.executeUpdate();
        }
    }

    public void mettreAJour(Client c) throws SQLException {
        String sql = "UPDATE clients SET nom=?, prenom=?, type=? WHERE id=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getType());
            ps.setInt   (4, c.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM clients WHERE id=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Client> lireTout() throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = ConnectionBDD.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String type = rs.getString("type");
                Client c = type.equals("VIP")
                    ? new ClientVip(rs.getString("nom"), rs.getString("prenom"))
                    : new ClientStandard(rs.getString("nom"), rs.getString("prenom"));

                try {
                    java.lang.reflect.Field field =
                        Client.class.getDeclaredField("id");
                    field.setAccessible(true);
                    field.set(c, rs.getInt("id"));
                } catch (Exception e) {
                    System.err.println("Erreur restauration ID client : "
                        + e.getMessage());
                }
                liste.add(c);
            }
        }
        return liste;
    }
}
