package tp.exercice2;

import java.io.Serializable;

/** Objet transférable par ObjectOutputStream. */
public class Voiture implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int CAPACITE = 300;
    private int carburant;
    private final String model;
    private final String type;

    public Voiture(String type, String model) {
        this.type = type;
        this.model = model;
        this.carburant = 0;
    }

    /** Ajoute du carburant et plafonne le réservoir à 300 litres. */
    public void setCarburant(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité doit être positive ou nulle.");
        }
        int place = CAPACITE - carburant;
        if (quantite <= place) {
            carburant += quantite;
            System.out.println("Le remplissage a été effectué sans problème.");
        } else {
            carburant = CAPACITE;
            System.out.println((quantite - place) + " litre(s) de carburant ont débordé.");
        }
    }

    public int getCarburant() { return carburant; }
    public int getCapacite() { return CAPACITE; }
    public String getModel() { return model; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return type + " " + model + " : " + carburant + "/" + CAPACITE + " litres";
    }
}
