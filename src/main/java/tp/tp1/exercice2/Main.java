package tp.tp1.exercice2;

import java.util.Arrays;
import tp.tp1.exercice1.Livre;

public class Main {
    public static Livre[] creerLivres() {
        Livre[] livres = new Livre[150];
        for (int i = 0; i < livres.length; i++) {
            String titre = String.format("Titre %03d", i);
            String auteur = String.format("Auteur %02d", i % 10);
            livres[i] = new Livre(titre, auteur, 20 + i, 100 + i);
        }
        return livres;
    }

    public static void main(String[] args) {
        Livre[] premier = creerLivres();
        Livre[] second = premier.clone();
        Arrays.sort(premier);
        Arrays.sort(second, new ComparateurLivres());

        System.out.println("Tri Comparable :");
        for (Livre livre : premier) {
            livre.afficheToi();
        }
        System.out.println("Tri Comparator :");
        for (Livre livre : second) {
            livre.afficheToi();
        }
    }
}
