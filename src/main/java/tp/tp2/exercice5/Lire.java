package tp.tp2.exercice5;

import java.io.File;

public class Lire {
    public static void main(String[] args) throws Exception {
        File dossier = new File(args.length > 0 ? args[0] : "target/tp2");
        for (String texte : Stockage.lireListe(new File(dossier, "chaines.ser"))) {
            System.out.println(texte);
        }
        Stockage stockage = new Stockage(new File(dossier, "personne.ser"));
        System.out.println(stockage.getPersonneFromFile());
    }
}
