package model;

public class Voiture {

    private String marque;
    private String modele;
    private String immatriculation;
    private int annee;
    private StatutVoiture statut;

    public Voiture(String marque, String modele, String immatriculation, int annee) {
        if (marque == null || marque.trim().isEmpty()
                || modele == null || modele.trim().isEmpty()
                || immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Marque, modèle ou immatriculation invalide. Vérifiez vos entrées.");
        }
        if (annee <= 0) {
            throw new IllegalArgumentException("Année invalide!!! Entrez une année valide.");
        }

        this.marque = marque.trim();
        this.modele = modele.trim();
        this.immatriculation = immatriculation.trim().toUpperCase();
        this.annee = annee;
        this.statut = StatutVoiture.DISPONIBLE;
    }

    // Definissons les Getters
    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public int getAnnee() {
        return annee;
    }

    public StatutVoiture getStatut() {
        return statut;
    }

    public void setStatut(StatutVoiture statut) {
        this.statut = statut;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    @Override
    public String toString() {
        return marque + " " + modele + " (" + immatriculation + " - " + annee + ")";
    }
}