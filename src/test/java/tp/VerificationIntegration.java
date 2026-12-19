package tp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import tp.exercice2.Voiture;

/** Tests réels des programmes, sans bibliothèque externe. Lancer via verifier.ps1. */
public class VerificationIntegration {
    private static final String JAVA = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    private static int verifications;

    public static void main(String[] args) throws Exception {
        message("ma première socket");
        messageUnicode();
        voiture(50, 50, "sans problème");
        voiture(300, 300, "sans problème");
        voiture(350, 300, "50 litre(s)");
        personnes();

        Voiture v = new Voiture("Berline", "Test");
        v.setCarburant(100);
        v.setCarburant(250);
        verifier(v.getCarburant() == 300, "Remplissages successifs");
        boolean refuse = false;
        try { v.setCarburant(-1); }
        catch (IllegalArgumentException attendu) { refuse = true; }
        verifier(refuse && v.getCarburant() == 300, "Quantité négative refusée");
        System.out.println("SUCCES : " + verifications + " vérifications.");
    }

    private static Process lancer(String classe, String... args) throws Exception {
        List<String> commande = new ArrayList<>(List.of(JAVA, "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-cp", "target/classes", classe));
        commande.addAll(List.of(args));
        return new ProcessBuilder(commande).redirectErrorStream(true).start();
    }

    private static int portLibre() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) { return socket.getLocalPort(); }
    }

    private static String client(String classe, String... args) throws Exception {
        Process p = lancer(classe, args);
        try {
            if (!p.waitFor(20, TimeUnit.SECONDS)) throw new AssertionError("Client bloqué : " + classe);
            String texte = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            verifier(p.exitValue() == 0, "Client : " + texte);
            return texte;
        } finally { p.destroyForcibly(); }
    }

    private static void message(String phrase) throws Exception {
        int port = portLibre();
        try (Serveur serveur = new Serveur("tp.exercice1.SocketServeur", "" + port)) {
            String resultat = client("tp.exercice1.SocketClient", "localhost", "" + port, phrase);
            verifier(resultat.contains("bien reçu"), "Accusé de réception");
            verifier(serveur.terminer().contains(phrase), "Phrase reçue sans altération");
        }
    }

    private static void voiture(int ajout, int attendu, String trace) throws Exception {
        int port = portLibre();
        try (Serveur serveur = new Serveur("tp.exercice2.ServeurVoiture", "" + port, "" + ajout)) {
            String resultat = client("tp.exercice2.ClientVoiture", "localhost", "" + port);
            verifier(resultat.contains("Après retour : Berline Renault : " + attendu + "/300"),
                    "Voiture retournée : " + resultat);
            verifier(serveur.terminer().contains(trace), "Traitement du remplissage");
        }
    }

    private static void messageUnicode() throws Exception {
        // Éviter la conversion des arguments de processus par la page de codes Windows.
        String phrase = "Bonjour à tous : été, العربية";
        int port = portLibre();
        try (Serveur serveur = new Serveur("tp.exercice1.SocketServeur", "" + port)) {
            try (java.net.Socket socket = Commun.connecter("localhost", port);
                 java.io.ObjectOutputStream sortie = new java.io.ObjectOutputStream(socket.getOutputStream())) {
                sortie.flush();
                try (java.io.ObjectInputStream entree = new java.io.ObjectInputStream(socket.getInputStream())) {
                    sortie.writeObject(phrase);
                    sortie.flush();
                    verifier("bien reçu".equals(entree.readObject()), "Réponse au message Unicode");
                }
            }
            verifier(serveur.terminer().contains(phrase), "Message Unicode conservé");
        }
    }

    private static void personnes() throws Exception {
        int port = portLibre();
        try (Serveur serveur = new Serveur("tp.exercice3.ServeurPersonnes", "" + port, "2")) {
            String premier = client("tp.exercice3.ClientPersonnes", "localhost", "" + port,
                    "20", "Amine", "22", "Sara");
            verifier(premier.contains("Amine ; identifiant du client : 1")
                    && premier.contains("Sara ; identifiant du client : 1"), "Identifiant stable");
            String second = client("tp.exercice3.ClientPersonnes", "localhost", "" + port,
                    "25", "Élodie");
            verifier(second.contains("Élodie ; identifiant du client : 2"), "Identifiant distinct");
            String journal = serveur.terminer();
            verifier(journal.contains("Amine, 20 ans") && journal.contains("Sara, 22 ans")
                    && journal.contains("Élodie, 25 ans"), "Noms et âges reçus");
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        verifications++;
    }

    private static final class Serveur implements AutoCloseable {
        private final Process processus;
        private final BufferedReader lecteur;

        Serveur(String classe, String... args) throws Exception {
            processus = lancer(classe, args);
            lecteur = new BufferedReader(new InputStreamReader(
                    processus.getInputStream(), StandardCharsets.UTF_8));
            try {
                String ligne = CompletableFuture.supplyAsync(() -> {
                    try { return lecteur.readLine(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                }).get(10, TimeUnit.SECONDS);
                if (ligne == null || !ligne.startsWith("PRET port=")) {
                    throw new AssertionError("Serveur indisponible : " + ligne);
                }
            } catch (Throwable e) {
                processus.destroyForcibly();
                lecteur.close();
                throw e;
            }
        }

        String terminer() throws Exception {
            if (!processus.waitFor(20, TimeUnit.SECONDS)) throw new AssertionError("Serveur bloqué");
            String journal = lecteur.lines().collect(java.util.stream.Collectors.joining("\n"));
            verifier(processus.exitValue() == 0, "Serveur : " + journal);
            return journal;
        }

        public void close() throws Exception {
            processus.destroyForcibly();
            lecteur.close();
        }
    }
}
