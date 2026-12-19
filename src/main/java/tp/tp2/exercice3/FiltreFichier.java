package tp.tp2.exercice3;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Locale;

public class FiltreFichier implements FilenameFilter {
    private final String extension;
    private final long size;

    public FiltreFichier(String extension, long size) {
        if (extension == null || extension.isBlank() || size < 0) {
            throw new IllegalArgumentException("Extension ou taille invalide.");
        }
        if (!extension.startsWith(".")) extension = "." + extension;
        this.extension = extension.toLowerCase(Locale.ROOT);
        this.size = size;
    }

    @Override
    public boolean accept(File dossier, String nom) {
        File fichier = new File(dossier, nom);
        return fichier.isFile() && nom.toLowerCase(Locale.ROOT).endsWith(extension)
                && fichier.length() >= size;
    }
}
