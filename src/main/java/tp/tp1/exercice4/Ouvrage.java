package tp.tp1.exercice4;

import java.util.Objects;

public class Ouvrage implements Comparable<Ouvrage> {
    private final String titre;
    private final double prix;
    private final int nbPages;

    public Ouvrage(String titre, double prix, int nbPages) {
        if (titre == null || !Double.isFinite(prix) || prix < 0 || nbPages < 0) {
            throw new IllegalArgumentException("Ouvrage invalide.");
        }
        this.titre = titre;
        this.prix = prix == 0 ? 0 : prix;
        this.nbPages = nbPages;
    }

    public String getTitre() { return titre; }
    public double getPrix() { return prix; }
    public int getNbPages() { return nbPages; }

    @Override
    public boolean equals(Object objet) {
        if (this == objet) return true;
        if (objet == null || getClass() != objet.getClass()) return false;
        Ouvrage autre = (Ouvrage) objet;
        return titre.equals(autre.titre) && Double.compare(prix, autre.prix) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(titre, prix);
    }

    @Override
    public int compareTo(Ouvrage autre) {
        int resultat = Double.compare(prix, autre.prix);
        if (resultat == 0) {
            resultat = titre.compareTo(autre.titre);
        }
        return resultat;
    }

    @Override
    public String toString() {
        return titre + " : " + prix + " DH";
    }
}
