package database;

import model.RoleUtilisateur;
import model.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    public void inserer(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateurs "
                   + "(nom_utilisateur, mot_de_passe, role) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNomUtilisateur());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getRole().name());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Utilisateur authentifier(String nomUtilisateur,
                                     String motDePasse) throws SQLException {
        String sql = "SELECT * FROM utilisateurs "
                   + "WHERE nom_utilisateur=? AND mot_de_passe=?";
        try (Connection conn = ConnectionBDD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomUtilisateur);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                        rs.getInt   ("id"),
                        rs.getString("nom_utilisateur"),
                        rs.getString("mot_de_passe"),
                        RoleUtilisateur.valueOf(rs.getString("role"))
                    );
                }
            }
        }
        return null;
    }

    public List<Utilisateur> lireTout() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs";
        try (Connection conn = ConnectionBDD.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Utilisateur(
                    rs.getInt   ("id"),
                    rs.getString("nom_utilisateur"),
                    rs.getString("mot_de_passe"),
                    RoleUtilisateur.valueOf(rs.getString("role"))
                ));
            }
        }
        return liste;
    }
}