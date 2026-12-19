package tp.tp5;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class VerificationRmi {
    private static int verifications;
    private static final String JAVA = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    private static final String CLASSES = Path.of("target/classes").toAbsolutePath().toString();

    public static void main(String[] args) throws Exception {
        int portRegistre = portLibre();
        int portService = portLibre();
        while (portRegistre == portService) {
            portService = portLibre();
        }

        Process serveur = lancer(null, "tp.tp5.Serveur",
                String.valueOf(portRegistre), String.valueOf(portService), "localhost");
        Path dossierClient = Files.createTempDirectory("tp5-client-");

        try {
            BufferedReader sortie = new BufferedReader(
                    new InputStreamReader(serveur.getInputStream(), StandardCharsets.UTF_8));
            String ligne = sortie.readLine();
            verifier(ligne != null && ligne.startsWith("Serveur prêt"), "Démarrage du serveur");

            Registry registre = LocateRegistry.getRegistry("localhost", portRegistre);
            CompteDistant compte = (CompteDistant) registre.lookup("Compte");
            verifier(compte.lire_solde() == 15.50, "Solde initial");

            compte.crediter(10);
            verifier(compte.lire_solde() == 25.50, "Crédit distant");
            compte.debiter(5);
            verifier(compte.lire_solde() == 20.50, "Débit distant");

            refuserDebit(compte, 21);
            refuserDebit(compte, -1);
            refuserDebit(compte, 0);
            refuserDebit(compte, Double.NaN);
            refuserDebit(compte, Double.POSITIVE_INFINITY);
            refuserCredit(compte, -1);
            refuserCredit(compte, 0);
            refuserCredit(compte, Double.NaN);
            refuserCredit(compte, Double.POSITIVE_INFINITY);
            verifier(compte.lire_solde() == 20.50, "Solde conservé après les refus");

            // Le client est lancé depuis un autre dossier.
            String texte = client(dossierClient, portRegistre, "solde");
            verifier(texte.contains("Solde : 20.50 DH"), "Client depuis un autre répertoire");
            texte = client(dossierClient, portRegistre, "crediter", "4.5");
            verifier(texte.contains("Solde : 25.00 DH"), "Commande crédit");
            texte = client(dossierClient, portRegistre, "debiter", "25");
            verifier(texte.contains("Solde : 0.00 DH"), "Commande débit et retrait de tout le solde");

            Process mauvaisClient = lancer(dossierClient, "tp.tp5.Client", "localhost",
                    String.valueOf(portRegistre), "debiter", "1");
            try {
                verifier(mauvaisClient.waitFor(10, TimeUnit.SECONDS), "Fin du client refusé");
                verifier(mauvaisClient.exitValue() != 0, "Échec signalé par le client");
            } finally {
                mauvaisClient.destroyForcibly();
            }
            verifier(compte.lire_solde() == 0, "Solde conservé après un découvert refusé");
        } finally {
            serveur.destroyForcibly();
            serveur.waitFor(5, TimeUnit.SECONDS);
            Files.deleteIfExists(dossierClient);
        }
        System.out.println("SUCCES TP5 : " + verifications + " verifications.");
    }

    private static void refuserDebit(CompteDistant compte, double montant) throws Exception {
        boolean refuse = false;
        try {
            compte.debiter(montant);
        } catch (IllegalArgumentException e) {
            refuse = true;
        }
        verifier(refuse, "Débit invalide refusé : " + montant);
    }

    private static void refuserCredit(CompteDistant compte, double montant) throws Exception {
        boolean refuse = false;
        try {
            compte.crediter(montant);
        } catch (IllegalArgumentException e) {
            refuse = true;
        }
        verifier(refuse, "Crédit invalide refusé : " + montant);
    }

    private static String client(Path dossier, int port, String... arguments) throws Exception {
        List<String> args = new ArrayList<>();
        args.add("localhost");
        args.add(String.valueOf(port));
        for (String argument : arguments) {
            args.add(argument);
        }

        Process client = lancer(dossier, "tp.tp5.Client", args.toArray(new String[0]));
        try {
            verifier(client.waitFor(10, TimeUnit.SECONDS), "Fin du client");
            String texte = new String(client.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            verifier(client.exitValue() == 0, "Exécution du client : " + texte);
            return texte;
        } finally {
            client.destroyForcibly();
        }
    }

    private static Process lancer(Path dossier, String classe, String... args) throws Exception {
        List<String> commande = new ArrayList<>();
        commande.add(JAVA);
        commande.add("-Dfile.encoding=UTF-8");
        commande.add("-Dstdout.encoding=UTF-8");
        commande.add("-Dstderr.encoding=UTF-8");
        commande.add("-cp");
        commande.add(CLASSES);
        commande.add(classe);
        for (String argument : args) {
            commande.add(argument);
        }
        ProcessBuilder lancement = new ProcessBuilder(commande);
        lancement.redirectErrorStream(true);
        if (dossier != null) {
            lancement.directory(dossier.toFile());
        }
        return lancement.start();
    }

    private static int portLibre() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static void verifier(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
        verifications++;
    }
}
