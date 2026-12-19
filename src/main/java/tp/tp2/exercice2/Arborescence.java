package tp.tp2.exercice2;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class Arborescence {
    public static void lister(String chemin) throws IOException {
        File dossier = new File(chemin);
        if (!dossier.isDirectory()) {
            throw new IOException("Répertoire introuvable : " + chemin);
        }
        lister(dossier, "", new HashSet<String>());
    }

    private static void lister(File fichier, String marge, Set<String> visites) throws IOException {
        if (fichier.isDirectory()) {
            System.out.println(marge + "[Dossier] " + fichier.getName());
            if (!visites.add(fichier.getCanonicalPath())) {
                System.out.println(marge + "  Déjà visité.");
                return;
            }
            File[] contenu = fichier.listFiles();
            if (contenu == null) {
                System.out.println(marge + "  Accès impossible.");
                return;
            }
            Arrays.sort(contenu);
            for (File element : contenu) {
                lister(element, marge + "  ", visites);
            }
        } else {
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(fichier.lastModified()));
            System.out.println(marge + fichier.getName() + " | " + date + " | " + fichier.length() + " octets");
        }
    }

    public static void main(String[] args) throws IOException {
        String dossier = ".";
        if (args.length > 0) dossier = args[0];
        lister(dossier);
    }
}
