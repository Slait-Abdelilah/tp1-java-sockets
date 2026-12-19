package tp.tp1.exercice1;

import java.util.Objects;

public class Livre implements Comparable<Livre> {
    private String titre;
    private String auteur;
    private double prix;
    private int nbPages;

    public Livre() {
        this("", "", 0, 0);
    }

    public Livre(String titre, String auteur, int nbPages) {
        this(titre, auteur, 0, nbPages);
    }

    public Livre(String titre, String auteur, double prix, int nbPages) {
        setTitre(titre);
        setAuteur(auteur);
        setPrix(prix);
        setNbPages(nbPages);
    }

    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public double getPrix() { return prix; }
    public int getNbPages() { return nbPages; }

    public void setTitre(String titre) {
        this.titre = Objects.requireNonNull(titre);
    }

    public void setAuteur(String auteur) {
        this.auteur = Objects.requireNonNull(auteur);
    }

    public void setPrix(double prix) {
        if (!Double.isFinite(prix) || prix < 0) {
            throw new IllegalArgumentException("Prix invalide.");
        }
        this.prix = prix == 0 ? 0 : prix;
    }

    public void setNbPages(int nbPages) {
        if (nbPages < 0) {
            throw new IllegalArgumentException("Nombre de pages négatif.");
        }
        this.nbPages = nbPages;
    }

    public void afficheToi() {
        System.out.println(toString());
    }

    @Override
    public String toString() {
        String textePrix = "Prix pas encore donné";
        if (prix > 0) {
            textePrix = prix + " DH";
        }
        return "(" + auteur + ", " + titre + ", " + textePrix + ", " + nbPages + " pages)";
    }

    @Override
    public boolean equals(Object objet) {
        if (this == objet) return true;
        if (objet == null || getClass() != objet.getClass()) return false;
        Livre autre = (Livre) objet;
        return titre.equals(autre.titre) && auteur.equals(autre.auteur)
                && Double.compare(prix, autre.prix) == 0 && nbPages == autre.nbPages;
    }

    @Override
    public int hashCode() {
        return Objects.hash(titre, auteur, prix, nbPages);
    }

    @Override
    public int compareTo(Livre autre) {
        int resultat = autre.auteur.compareTo(auteur);
        if (resultat == 0) {
            resultat = autre.titre.compareTo(titre);
        }
        return resultat;
    }
}
