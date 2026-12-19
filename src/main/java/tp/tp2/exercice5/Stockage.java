package tp.tp2.exercice5;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Stockage {
    private final File fichierPersonne;

    public Stockage(File fichierPersonne) {
        this.fichierPersonne = fichierPersonne;
    }

    public static void sauvegarderListe(List<String> liste, File fichier) throws IOException {
        try (ObjectOutputStream sortie = new ObjectOutputStream(new FileOutputStream(fichier))) {
            sortie.writeObject(new ArrayList<String>(liste));
        }
    }

    public static ArrayList<String> lireListe(File fichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entree = new ObjectInputStream(new FileInputStream(fichier))) {
            entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=5;maxrefs=10000;maxbytes=1000000;java.util.ArrayList;java.lang.String;java.lang.Object;!*"));
            Object objet = entree.readObject();
            if (!(objet instanceof ArrayList<?>)) throw new IOException("Liste attendue.");
            ArrayList<String> resultat = new ArrayList<>();
            for (Object valeur : (ArrayList<?>) objet) {
                if (!(valeur instanceof String)) throw new IOException("Chaîne attendue.");
                resultat.add((String) valeur);
            }
            return resultat;
        }
    }

    public void SavePersonneToFile(Personne personne) throws IOException {
        try (ObjectOutputStream sortie = new ObjectOutputStream(new FileOutputStream(fichierPersonne))) {
            sortie.writeObject(personne);
        }
    }

    public Personne getPersonneFromFile() throws IOException, ClassNotFoundException {
        try (ObjectInputStream entree = new ObjectInputStream(new FileInputStream(fichierPersonne))) {
            entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=5;maxrefs=100;maxbytes=1000000;tp.tp2.exercice5.Personne;java.lang.String;!*"));
            Object objet = entree.readObject();
            if (!(objet instanceof Personne)) throw new IOException("Personne attendue.");
            return (Personne) objet;
        }
    }
}
