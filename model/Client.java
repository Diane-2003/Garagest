package model;

import java.util.ArrayList;
import java.util.List;

//La classe cliwnt est une classe abstraite
public abstract class Client {

    private String nom;
    private String prenom;
    private int id;
    // ici j'initialise idIncr pour gerer l'autoincrementation des id des clients
    private static int idIncr = 0;
    private final List<Voiture> voituresConfiees = new ArrayList<>();

    public Client(String nom, String prenom) {
        if (nom == null || nom.trim().isEmpty()
                || prenom == null || prenom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom ou le prénom est invalide.");
        }
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.id = ++idIncr;
        // trim() est utilise ici pour nettoyer les espaces en début et fin de saisie
    }

    // Methodes abstraites qui seront implementees
    public abstract int getNombreMaxVoitures();

    public abstract String getType();

    public boolean peutConfierPlus() {
        return voituresConfiees.size() < getNombreMaxVoitures();
    }

    public void ajouterVoiture(Voiture v) {
        voituresConfiees.add(v);
    }

    public boolean retirerVoiture(Voiture v) {
        return voituresConfiees.remove(v);
    }

    public List<Voiture> getVoituresConfiees() {
        return new ArrayList<>(voituresConfiees);
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    // ici je creer une methode pour afficher le client avec sont statut directement
    @Override
    public String toString() {
        return nom + " " + prenom + " (ID: " + id + " | " + getType() + ")";
    }
}
