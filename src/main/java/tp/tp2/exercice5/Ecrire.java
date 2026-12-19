package tp.tp2.exercice5;

import java.io.File;
import java.util.ArrayList;

public class Ecrire {
    public static void main(String[] args) throws Exception {
        File dossier = new File(args.length > 0 ? args[0] : "target/tp2");
        if (!dossier.isDirectory() && !dossier.mkdirs()) {
            throw new java.io.IOException("Création du dossier impossible.");
        }
        ArrayList<String> liste = new ArrayList<>();
        liste.add("Java");
        liste.add("Fichiers");
        liste.add("Sérialisation");
        Stockage.sauvegarderListe(liste, new File(dossier, "chaines.ser"));
        Stockage stockage = new Stockage(new File(dossier, "personne.ser"));
        stockage.SavePersonneToFile(new Personne("Slait", "Abdelilah", 22));
        System.out.println("Liste et personne sauvegardées dans " + dossier);
    }
}
