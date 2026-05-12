package database;

import model.StatutVoiture;
import model.Voiture;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//La Data Access Object Centralise toutes les opérations SQL liées à la table voitures.
//ona donc Chaque méthode qui correspond à une opération CRUD précise.
 
public class VoitureDAO {

    public void inserer(Voiture v) throws SQLException {
        String sql = "INSERT INTO voitures (marque, modele, immatriculation, annee, statut) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getMarque());
            ps.setString(2, v.getModele());
            ps.setString(3, v.getImmatriculation());
            ps.setInt   (4, v.getAnnee());
            ps.setString(5, v.getStatut().name());
            ps.executeUpdate();
        }
    }

   
    public void mettreAJour(Voiture v) throws SQLException {
        String sql = "UPDATE voitures SET marque=?, modele=?, annee=?, statut=? "
                   + "WHERE immatriculation=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getMarque());
            ps.setString(2, v.getModele());
            ps.setInt   (3, v.getAnnee());
            ps.setString(4, v.getStatut().name());
            ps.setString(5, v.getImmatriculation());
            ps.executeUpdate();
        }
    }

    // Ici on supprime une voiture par grace a son immatriculation
    public void supprimer(String immatriculation) throws SQLException {
        String sql = "DELETE FROM voitures WHERE immatriculation=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            ps.executeUpdate();
        }
    }

    // Ici on retourne toutes les voitures enregistrées
    public List<Voiture> lireTout() throws SQLException {
        List<Voiture> liste = new ArrayList<>();
        String sql = "SELECT * FROM voitures";
        try (Connection conn = ConnectionBDD.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Voiture v = new Voiture(
                    rs.getString("marque"),
                    rs.getString("modele"),
                    rs.getString("immatriculation"),
                    rs.getInt   ("annee")
                );
                v.setStatut(StatutVoiture.valueOf(rs.getString("statut")));
                liste.add(v);
            }
        }
        return liste;
    }
}