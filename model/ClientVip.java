package model;

public class ClientVip extends Client {

    public ClientVip(String nom, String prenom) {
        super(nom, prenom);
    }

    @Override
    public int getNombreMaxVoitures() { return 5; }

    @Override
    public String getType() { return "VIP"; }
}