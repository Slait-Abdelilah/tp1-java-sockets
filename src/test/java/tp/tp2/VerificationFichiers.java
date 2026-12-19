package tp.tp2;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tp.tp2.exercice1.Moyenne;
import tp.tp2.exercice2.Arborescence;
import tp.tp2.exercice3.FiltreFichier;
import tp.tp2.exercice4.CopieFichiers;
import tp.tp2.exercice5.Personne;
import tp.tp2.exercice5.Stockage;

public class VerificationFichiers {
    private static int nombre;

    public static void main(String[] args) throws Exception {
        verifier(Moyenne.calculer(scanner("14 8 10 6 -1 999")) == 9.5, "Moyenne réelle des quatre nombres");
        verifier(Moyenne.calculer(scanner("0 0 -1")) == 0, "Moyenne nulle");
        verifier(Double.isNaN(Moyenne.calculer(scanner("-1"))), "Saisie vide");
        verifier(Moyenne.calculer(scanner("texte -2 10 20 -1")) == 15, "Saisies invalides ignorées");

        Path dossier = Files.createTempDirectory("tp2-verification-");
        try {
            Path source = dossier.resolve("source.bin");
            byte[] donnees = new byte[10000];
            new Random(12).nextBytes(donnees);
            Files.write(source, donnees);
            File copie = dossier.resolve("copie.bin").toFile();
            CopieFichiers.copierOctets(source.toFile(), copie);
            verifier(Arrays.equals(donnees, Files.readAllBytes(copie.toPath())), "Copie octets");
            CopieFichiers.copierAvecTampon(source.toFile(), copie);
            verifier(Arrays.equals(donnees, Files.readAllBytes(copie.toPath())), "Copie tampon");
            boolean refuse = false;
            try { CopieFichiers.copierOctets(source.toFile(), source.toFile()); }
            catch (IOException e) { refuse = true; }
            verifier(refuse && Arrays.equals(donnees, Files.readAllBytes(source)), "Même fichier protégé");
            Path texte = dossier.resolve("texte.txt");
            Files.writeString(texte, "été\nBonjour", StandardCharsets.UTF_8);
            CopieFichiers.copierTexte(texte.toFile(), copie);
            verifier(Files.readString(copie.toPath()).equals(
                    "ÉTÉ" + System.lineSeparator() + "BONJOUR" + System.lineSeparator()), "Copie texte modifiée");

            HttpServer serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            serveur.createContext("/fichier", new HttpHandler() {
                @Override public void handle(HttpExchange requete) throws IOException {
                    requete.sendResponseHeaders(200, donnees.length);
                    try (OutputStream sortie = requete.getResponseBody()) { sortie.write(donnees); }
                }
            });
            serveur.start();
            try {
                CopieFichiers.telecharger("http://127.0.0.1:" + serveur.getAddress().getPort() + "/fichier", copie);
                verifier(Arrays.equals(donnees, Files.readAllBytes(copie.toPath())), "Téléchargement HTTP binaire");
            } finally { serveur.stop(0); }

            Files.write(dossier.resolve("grand.EXE"), new byte[10]);
            Files.write(dossier.resolve("petit.exe"), new byte[2]);
            Files.createDirectory(dossier.resolve("dossier.exe"));
            String[] noms = dossier.toFile().list(new FiltreFichier("exe", 10));
            verifier(noms != null && noms.length == 1 && noms[0].equals("grand.EXE"), "Filtre extension et taille");
            Files.createDirectory(dossier.resolve("sous-dossier"));
            Files.writeString(dossier.resolve("sous-dossier/enfant.txt"), "abc");
            ByteArrayOutputStream trace = new ByteArrayOutputStream();
            PrintStream console = System.out;
            try (PrintStream capture = new PrintStream(trace, true, StandardCharsets.UTF_8)) {
                System.setOut(capture);
                Arborescence.lister(dossier.toString());
            } finally { System.setOut(console); }
            String affichage = trace.toString(StandardCharsets.UTF_8);
            verifier(affichage.contains("    enfant.txt") && affichage.contains("3 octets"), "Arborescence et indentation");

            File liste = dossier.resolve("liste.ser").toFile();
            ArrayList<String> chaines = new ArrayList<>(List.of("Java", "été", "العربية"));
            Stockage.sauvegarderListe(chaines, liste);
            verifier(Stockage.lireListe(liste).equals(chaines), "Liste sérialisée");
            Stockage stockage = new Stockage(dossier.resolve("personne.ser").toFile());
            stockage.SavePersonneToFile(new Personne("Slait", "Abdelilah", 22));
            Personne personne = stockage.getPersonneFromFile();
            verifier(personne.getNom().equals("Slait") && personne.getPrenom().equals("Abdelilah")
                    && personne.getAge() == 22, "Personne sérialisée");
        } finally {
            supprimer(dossier.toFile());
        }
        System.out.println("SUCCES TP2 : " + nombre + " verifications.");
    }

    private static Scanner scanner(String texte) {
        return new Scanner(texte).useLocale(Locale.ROOT);
    }

    private static void supprimer(File fichier) throws IOException {
        if (fichier.isDirectory()) {
            File[] enfants = fichier.listFiles();
            if (enfants != null) {
                for (File enfant : enfants) supprimer(enfant);
            }
        }
        Files.deleteIfExists(fichier.toPath());
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        nombre++;
    }
}
