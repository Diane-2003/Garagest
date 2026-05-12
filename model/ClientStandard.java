package model;

public class ClientStandard extends Client {

    public ClientStandard(String nom, String prenom) {
        super(nom, prenom);
    }

    @Override
    public int getNombreMaxVoitures() { return 2; }

    @Override
    public String getType() { return "STANDARD"; }
}