package tp.tp2.exercice4;

import java.io.*;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

public class CopieFichiers {
    private static void verifierFichiers(File source, File destination) throws IOException {
        if (!source.isFile()) throw new IOException("Fichier source introuvable.");
        if (source.getCanonicalFile().equals(destination.getCanonicalFile())
                || (destination.exists() && Files.isSameFile(source.toPath(), destination.toPath()))) {
            throw new IOException("La source et la destination doivent être différentes.");
        }
    }

    public static void copierOctets(File source, File destination) throws IOException {
        verifierFichiers(source, destination);
        try (FileInputStream entree = new FileInputStream(source);
             FileOutputStream sortie = new FileOutputStream(destination)) {
            int valeur;
            while ((valeur = entree.read()) != -1) {
                sortie.write(valeur);
            }
        }
    }

    public static void copierAvecTampon(File source, File destination) throws IOException {
        verifierFichiers(source, destination);
        try (BufferedInputStream entree = new BufferedInputStream(new FileInputStream(source));
             BufferedOutputStream sortie = new BufferedOutputStream(new FileOutputStream(destination))) {
            int valeur;
            while ((valeur = entree.read()) != -1) {
                sortie.write(valeur);
            }
        }
    }

    public static void copierTexte(File source, File destination) throws IOException {
        verifierFichiers(source, destination);
        try (BufferedReader entree = new BufferedReader(new FileReader(source, StandardCharsets.UTF_8));
             BufferedWriter sortie = new BufferedWriter(new FileWriter(destination, StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = entree.readLine()) != null) {
                sortie.write(ligne.toUpperCase(Locale.ROOT));
                sortie.newLine();
            }
        }
    }

    public static void telecharger(String lien, File destination) throws IOException {
        URLConnection connexion = URI.create(lien).toURL().openConnection();
        connexion.setConnectTimeout(10000);
        connexion.setReadTimeout(10000);
        try (BufferedInputStream entree = new BufferedInputStream(connexion.getInputStream());
             BufferedOutputStream sortie = new BufferedOutputStream(new FileOutputStream(destination))) {
            byte[] tampon = new byte[4096];
            int nombre;
            while ((nombre = entree.read(tampon)) != -1) {
                sortie.write(tampon, 0, nombre);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.out.println("Usage : CopieFichiers octets|tampon|texte|url source destination");
            return;
        }
        File destination = new File(args[2]);
        switch (args[0]) {
            case "octets": copierOctets(new File(args[1]), destination); break;
            case "tampon": copierAvecTampon(new File(args[1]), destination); break;
            case "texte": copierTexte(new File(args[1]), destination); break;
            case "url": telecharger(args[1], destination); break;
            default: throw new IllegalArgumentException("Mode inconnu.");
        }
        System.out.println("Fichier créé : " + destination);
    }
}
