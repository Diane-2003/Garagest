package model;

public class Utilisateur {

    private int id;
    private String nomUtilisateur;
    private String motDePasse;
    private RoleUtilisateur role;

    public Utilisateur(int id, String nomUtilisateur,
                       String motDePasse, RoleUtilisateur role) {
        if (nomUtilisateur == null || nomUtilisateur.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom d'utilisateur invalide.");
        }
        if (motDePasse == null || motDePasse.trim().isEmpty()) {
            throw new IllegalArgumentException("Mot de passe invalide.");
        }
        this.id             = id;
        this.nomUtilisateur = nomUtilisateur.trim();
        this.motDePasse     = motDePasse;
        this.role           = role;
    }

    public int              getId()             { return id; }
    public String           getNomUtilisateur() { return nomUtilisateur; }
    public String           getMotDePasse()     { return motDePasse; }
    public RoleUtilisateur  getRole()           { return role; }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur.trim();
    }
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
    public void setRole(RoleUtilisateur role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return nomUtilisateur + " (" + role + ")";
    }
}