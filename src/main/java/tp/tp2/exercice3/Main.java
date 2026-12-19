package tp.tp2.exercice3;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        String chemin = args.length > 0 ? args[0] : ".";
        File dossier = new File(chemin);
        File[] fichiers = dossier.listFiles();
        if (!dossier.isDirectory() || fichiers == null) {
            throw new IOException("Répertoire inaccessible.");
        }

        System.out.println("a. Fichiers .exe sans filtre :");
        for (File fichier : fichiers) {
            if (fichier.isFile() && fichier.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".exe")) {
                System.out.println(fichier.getName());
            }
        }

        System.out.println("b. Fichiers .exe avec FilenameFilter :");
        FilenameFilter filtreExe = new FilenameFilter() {
            @Override
            public boolean accept(File rep, String nom) {
                return new File(rep, nom).isFile()
                        && nom.toLowerCase(java.util.Locale.ROOT).endsWith(".exe");
            }
        };
        afficher(dossier.list(filtreExe));

        String extension = args.length > 1 ? args[1] : ".exe";
        long taille = args.length > 2 ? Long.parseLong(args[2]) : 0;
        System.out.println("c. Extension " + extension + ", taille minimale " + taille + " octets :");
        afficher(dossier.list(new FiltreFichier(extension, taille)));
    }

    private static void afficher(String[] noms) throws IOException {
        if (noms == null) throw new IOException("Lecture du dossier impossible.");
        java.util.Arrays.sort(noms);
        for (String nom : noms) {
            System.out.println(nom);
        }
    }
}
