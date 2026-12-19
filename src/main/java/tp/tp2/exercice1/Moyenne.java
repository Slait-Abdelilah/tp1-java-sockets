package tp.tp2.exercice1;

import java.util.Locale;
import java.util.Scanner;

public class Moyenne {
    public static double calculer(Scanner entree) {
        double somme = 0;
        int nombre = 0;
        while (entree.hasNext()) {
            if (!entree.hasNextDouble()) {
                System.out.println("Valeur ignorée : " + entree.next());
                continue;
            }
            double valeur = entree.nextDouble();
            if (valeur == -1) break;
            if (!Double.isFinite(valeur) || valeur < 0 || !Double.isFinite(somme + valeur)) {
                System.out.println("Nombre invalide.");
                continue;
            }
            somme += valeur;
            nombre++;
        }
        if (nombre == 0) return Double.NaN;
        return somme / nombre;
    }

    public static void main(String[] args) {
        Scanner entree = new Scanner(System.in);
        entree.useLocale(Locale.ROOT);
        System.out.println("Donner les nombres (terminer par -1) :");
        double moyenne = calculer(entree);
        if (Double.isNaN(moyenne)) {
            System.out.println("Aucun nombre saisi.");
        } else {
            System.out.println("Moyenne : " + moyenne);
        }
    }
}
