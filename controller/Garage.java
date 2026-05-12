package controller;
import java.util.ArrayList;
import java.util.List;
import model.*;
import database.*;
import java.sql.SQLException;

public class Garage {

    private final List<Voiture> voitures = new ArrayList<>();
    private final List<Client> clients = new ArrayList<>();

    public Garage(String nom, String adresse) {
        
    }

    // Gestion des clients
    public void ajouterClient(Client client) throws SQLException {
        new ClientDAO().inserer(client);
        // Recharger depuis la BDD pour récupérer l'ID auto-généré
        clients.clear();
        clients.addAll(new ClientDAO().lireTout());
    }

    public Client getClientParId(int id) {
        for (Client c : clients) {
            if (c.getId() == id)
                return c;
        }
        return null;
    }

    public List<Client> getClients() {
        return new ArrayList<>(clients);
    }

    public void modifierClient(int id, String nouveauNom,
            String nouveauPrenom, String nouveauType) throws Exception {
        Client ancien = getClientParId(id);
        if (ancien == null) {
            throw new IllegalArgumentException("Client introuvable.");
        }
        if (nouveauNom == null || nouveauNom.trim().isEmpty()
                || nouveauPrenom == null || nouveauPrenom.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom ou prénom invalide.");
        }

        if (ancien.getType().equalsIgnoreCase(nouveauType)) {
            ancien.setNom(nouveauNom.trim());
            ancien.setPrenom(nouveauPrenom.trim());
            return;
        }

        Client nouveau = nouveauType.equals("VIP")
                ? new ClientVip(nouveauNom.trim(), nouveauPrenom.trim())
                : new ClientStandard(nouveauNom.trim(), nouveauPrenom.trim());

        if (ancien.getVoituresConfiees().size() > nouveau.getNombreMaxVoitures()) {
            throw new Exception(
                    "Impossible de passer en " + nouveauType
                            + " : ce client a " + ancien.getVoituresConfiees().size()
                            + " voiture(s) confiée(s), limite = " + nouveau.getNombreMaxVoitures() + ".");
        }

        // Transfert des voitures confiées vers le nouvel objet
        for (Voiture v : ancien.getVoituresConfiees()) {
            nouveau.ajouterVoiture(v);
        }

        // Restauration de l'ID d'origine
        try {
            java.lang.reflect.Field field = Client.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(nouveau, id);
        } catch (Exception e) {
            System.err.println("Erreur restauration ID : " + e.getMessage());
        }

        // Remplacement dans la liste
        int index = clients.indexOf(ancien);
        clients.set(index, nouveau);
    }

    public void supprimerClient(int id) throws Exception {
        Client c = getClientParId(id);
        if (c == null) {
            throw new IllegalArgumentException("Client introuvable.");
        }
        if (!c.getVoituresConfiees().isEmpty()) {
            throw new Exception(
                    "Impossible de supprimer ce client : il a encore "
                            + c.getVoituresConfiees().size() + " voiture(s) confiée(s).");
        }
        new ClientDAO().supprimer(id);
        clients.remove(c);
    }

    // Gestion des voitures

    public void ajouterVoiture(Voiture voiture) throws SQLException {
        if (getVoitureParImmat(voiture.getImmatriculation()) != null) {
            throw new IllegalArgumentException(
                    "Une voiture avec cette immatriculation existe déjà.");
        }
        new VoitureDAO().inserer(voiture);
        voitures.add(voiture);
    }

    public Voiture getVoitureParImmat(String immat) {
        for (Voiture v : voitures) {
            if (v.getImmatriculation().equalsIgnoreCase(immat))
                return v;
        }
        return null;
    }

    public List<Voiture> getVoituresDisponibles() {
        List<Voiture> dispo = new ArrayList<>();
        for (Voiture v : voitures) {
            if (v.getStatut() == StatutVoiture.DISPONIBLE)
                dispo.add(v);
        }
        return dispo;
    }

    public List<Voiture> getToutesVoitures() {
        return new ArrayList<>(voitures);
    }

    public void modifierVoiture(String immatActuelle, String nouvelleMarque,
            String nouveauModele, int nouvelleAnnee) {
        Voiture v = getVoitureParImmat(immatActuelle);
        if (v == null) {
            throw new IllegalArgumentException("Voiture introuvable.");
        }
        if (nouvelleMarque == null || nouvelleMarque.trim().isEmpty()
                || nouveauModele == null || nouveauModele.trim().isEmpty()) {
            throw new IllegalArgumentException("Marque ou modèle invalide.");
        }
        if (nouvelleAnnee <= 0) {
            throw new IllegalArgumentException("Année invalide.");
        }
        v.setMarque(nouvelleMarque.trim());
        v.setModele(nouveauModele.trim());
        v.setAnnee(nouvelleAnnee);
    }

    public void supprimerVoiture(String immat) throws Exception {
        Voiture v = getVoitureParImmat(immat);
        if (v == null) {
            throw new IllegalArgumentException("Voiture introuvable.");
        }
        if (v.getStatut() == StatutVoiture.EN_REPARATION) {
            throw new Exception(
                    "Impossible de supprimer une voiture en cours de réparation.");
        }
        new VoitureDAO().supprimer(immat);
        voitures.remove(v);
    }

    // Implementons maintenant les methodes deposer deposer Voiture et recuperer
    // voiture
    // methode deposer voiture
    public void deposerVoiture(Client client, Voiture voiture) throws Exception {
        if (client == null || voiture == null) {
            throw new IllegalArgumentException("Client ou voiture manquant.");
        }
        if (getVoitureParImmat(voiture.getImmatriculation()) == null) {
            throw new IllegalArgumentException(
                    "Cette voiture n'est pas enregistrée dans le garage.");
        }
        if (voiture.getStatut() == StatutVoiture.EN_REPARATION) {
            throw new Exception("Cette voiture est déjà en cours de réparation.");
        }
        if (!client.peutConfierPlus()) {
            throw new Exception(
                    "Limite atteinte : ce client ne peut confier plus de "
                            + client.getNombreMaxVoitures() + " véhicule(s).");
        }

        voiture.setStatut(StatutVoiture.EN_REPARATION);
        client.ajouterVoiture(voiture);

        try {
            new VoitureDAO().mettreAJour(voiture);
            new ReparationDAO().enregistrerDepot(client, voiture);
        } catch (SQLException e) {
            System.err.println("Erreur de dépôt en BDD : " + e.getMessage());
        }
    }

    // methode recuperer voiture
    public void recupererVoiture(Client client, Voiture voiture) throws Exception {
        if (client == null || voiture == null) {
            throw new IllegalArgumentException("Client ou voiture manquant.");
        }
        if (voiture.getStatut() != StatutVoiture.EN_REPARATION) {
            throw new Exception(
                    "Cette voiture n'est pas en réparation. "
                            + "Sélectionnez une voiture avec le statut EN_REPARATION.");
        }
        if (!client.getVoituresConfiees().contains(voiture)) {
            throw new Exception(
                    "Cette voiture ne figure pas dans les véhicules confiés par ce client.");
        }

        voiture.setStatut(StatutVoiture.DISPONIBLE);
        client.retirerVoiture(voiture);

        try {
            new VoitureDAO().mettreAJour(voiture);
            new ReparationDAO().enregistrerRecuperation(client, voiture);
        } catch (SQLException e) {
            System.err.println("Erreur de récupération en de voiture BDD : " + e.getMessage());
        }
    }

    // Ici on defini la methode sauvegarder
    public void sauvegarder() {
        VoitureDAO voitureDAO = new VoitureDAO();
        ClientDAO clientDAO = new ClientDAO();
        try {
            for (Voiture v : voitures) {
                voitureDAO.mettreAJour(v);
            }
            for (Client c : clients) {
                clientDAO.mettreAJour(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde de la BDD : " + e.getMessage());
        }
    }

    // Ici on defini la methode de chargement des donnees

    public void charger() {
        try {
            for (Voiture v : new VoitureDAO().lireTout()) {
                voitures.add(v);
            }
            for (Client c : new ClientDAO().lireTout()) {
                clients.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors du chargement de la BDD : " + e.getMessage());
        }
    }

}