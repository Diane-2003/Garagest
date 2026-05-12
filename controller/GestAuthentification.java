package controller;

import model.RoleUtilisateur;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.UtilisateurDAO;

public class GestAuthentification {

    private final List<Utilisateur> utilisateurs = new ArrayList<>();


    public GestAuthentification() {
        // Comptes par défaut créés au démarrage
        try {
            utilisateurs.addAll(new UtilisateurDAO().lireTout());
        } catch (SQLException e) {
            System.err.println("Erreur lors du chargement des utilisateurs : " + e.getMessage());

            utilisateurs.add(new Utilisateur(0, "admin",
                    "Djomo", RoleUtilisateur.ADMIN));
        }
    }

    // Creeons un nouvel user
    public void ajouterUtilisateur(String nomUtilisateur,
            String motDePasse,
            RoleUtilisateur role) throws SQLException {
        if (rechercherParNom(nomUtilisateur) != null) {
            throw new IllegalArgumentException(
                    "Ce nom d'utilisateur existe déjà.");
        }
        Utilisateur u = new Utilisateur(0, nomUtilisateur, motDePasse, role);
        new UtilisateurDAO().inserer(u);
        // Recharger depuis la BDD pour récupérer l'ID auto-généré
        utilisateurs.clear();
        utilisateurs.addAll(new UtilisateurDAO().lireTout());
    }

    public Utilisateur authentifier(String nomUtilisateur, String motDePasse) {
    try {
        return new UtilisateurDAO().authentifier(nomUtilisateur, motDePasse);
    } catch (SQLException e) {
        System.err.println("Erreur authentification BDD : " + e.getMessage());
        for (Utilisateur u : utilisateurs) {
            if (u.getNomUtilisateur().equals(nomUtilisateur)
                    && u.getMotDePasse().equals(motDePasse)) return u;
        }
        return null;
    }
}

    public List<Utilisateur> getUtilisateurs() {
        return new ArrayList<>(utilisateurs);
    }

    public Utilisateur rechercherParNom(String nom) {
        for (Utilisateur u : utilisateurs) {
            if (u.getNomUtilisateur().equalsIgnoreCase(nom))
                return u;
        }
        return null;
    }

    public void supprimerUtilisateur(int id) throws Exception {
        Utilisateur u = getUtilisateurs().stream()
                .filter(x -> x.getId() == id)
                .findFirst().orElse(null);
        if (u == null)
            throw new Exception("Utilisateur introuvable.");
        new UtilisateurDAO().supprimer(id);
        utilisateurs.remove(u);
    }
}