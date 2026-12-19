package tp.tp6;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import tp.tp6.exercice3.Compteur;
import tp.tp6.exercice5.Compte;
import tp.tp6.exercice5.Tache;

/** Vérifie les invariants et les blocages, sans imposer un ordre d'ordonnancement. */
public class VerificationMultithreading {
    private static int verifications;
    private static final List<Throwable> erreurs = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws Exception {
        PrintStream console = System.out;
        // Les modèles écrivent leurs traces ; conserver uniquement le bilan des tests.
        try (PrintStream silencieux = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(silencieux);
            try {
                programmes();
                compte();
                fileUneCase();
                for (int capacite : new int[] {1, 2, 20}) buffer(capacite);
                attentesBuffer();
                interruptionCompteur();
                verifier(erreurs.isEmpty(), "Erreurs de threads : " + erreurs);
            } finally { System.setOut(console); }
        }
        console.println("SUCCES TP6 : " + verifications + " verifications.");
    }

    private static void programmes() throws Exception {
        String alphabet = programme("tp.tp6.exercice2.Main");
        verifier(alphabet.lines().filter(s -> s.startsWith("Lettre : ")).toList().equals(
                IntStream.range(0, 26).mapToObj(i -> "Lettre : " + (char) ('a' + i)).toList()),
                "26 lettres dans l'ordre");
        verifier(alphabet.lines().filter(s -> s.startsWith("Nombre : ")).toList().equals(
                IntStream.rangeClosed(1, 26).mapToObj(i -> "Nombre : " + i).toList()),
                "26 nombres dans l'ordre");

        String compteurs = programme("tp.tp6.exercice3.Main");
        verifier(compteurs.lines().filter(s -> s.startsWith("Croissant : ")).count() == 10,
                "10 itérations croissantes");
        verifier(compteurs.lines().filter(s -> s.startsWith("Décroissant : ")).count() == 10,
                "10 itérations décroissantes");
        verifier(compteurs.contains("Valeurs finales : 10, -10"), "Valeurs finales compteurs");

        String noms = programme("tp.tp6.exercice4.Main");
        for (String methode : List.of("Thread", "Runnable")) {
            for (int t = 1; t <= 3; t++) {
                String nom = methode + "-" + t;
                verifier(noms.lines().filter(s -> s.startsWith(nom + " : ")).toList().equals(
                        IntStream.rangeClosed(1, 20).mapToObj(i -> nom + " : " + i).toList()),
                        "20 affichages de " + nom);
                verifier(noms.lastIndexOf(nom + " : 20") < noms.indexOf("Fin méthode " + methode),
                        "join attend " + nom);
            }
        }

        String banque = programme("tp.tp6.exercice5.Main");
        verifier(banque.lines().filter(s -> s.contains(" retire 20 DH")).count() == 10,
                "10 retraits acceptés au total");
        verifier(banque.lines().filter(s -> s.contains("solde insuffisant")).count() == 10,
                "10 retraits refusés");
        verifier(banque.contains("Solde final : 0 DH"), "Solde final du programme");

        String uneCase = programme("tp.tp6.exercice6.Main", "12");
        verifier(uneCase.lines().filter(s -> s.startsWith("Pris : ")).toList().equals(
                IntStream.range(0, 12).mapToObj(i -> "Pris : " + i).toList()), "Programme une case FIFO");
        verifier(uneCase.contains("Échanges terminés : 12"), "Programme une case terminé");

        String circulaire = programme("tp.tp6.exercice7.Main", "2", "30", "0", "0");
        verifier(circulaire.lines().filter(s -> s.startsWith("Consommateur a prélevé : ")).toList().equals(
                IntStream.range(0, 30).mapToObj(i -> "Consommateur a prélevé : " + i).toList()),
                "Programme buffer FIFO");
        verifier(circulaire.contains("objets restants : 0"), "Programme buffer vidé");
    }

    private static String programme(String classe, String... args) throws Exception {
        List<String> commande = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-cp", "target/classes", classe));
        commande.addAll(List.of(args));
        Process processus = new ProcessBuilder(commande).redirectErrorStream(true).start();
        try {
            verifier(processus.waitFor(20, TimeUnit.SECONDS), "Programme bloqué : " + classe);
            String texte = new String(processus.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            verifier(processus.exitValue() == 0, classe + " : " + texte);
            return texte;
        } finally { processus.destroyForcibly(); }
    }

    private static void compte() throws Exception {
        Compte compte = new Compte();
        verifier(compte.getSolde() == 200, "Solde initial");
        Tache job = new Tache(compte, 0);
        Thread p1 = demarrer(job::run);
        Thread p2 = demarrer(job::run);
        terminer(p1);
        terminer(p2);
        verifier(compte.getSolde() == 0, "Retraits concurrents sans découvert");
        boolean refuse = false;
        try { compte.retirer(20); }
        catch (IllegalStateException attendu) { refuse = true; }
        verifier(refuse && compte.getSolde() == 0, "Découvert refusé sans mutation");
        refuse = false;
        try { compte.retirer(-20); }
        catch (IllegalArgumentException attendu) { refuse = true; }
        verifier(refuse && compte.getSolde() == 0, "Retrait négatif refusé");
    }

    private static void fileUneCase() throws Exception {
        tp.tp6.exercice6.FileAttente file = new tp.tp6.exercice6.FileAttente();
        AtomicInteger recu = new AtomicInteger(-1);
        Thread consommateur = demarrer(() -> recu.set(file.prendre()));
        attendreEtat(consommateur, Thread.State.WAITING);
        file.mettre(42);
        terminer(consommateur);
        verifier(recu.get() == 42, "Réveil du consommateur sur file vide");

        file.mettre(10);
        Thread producteur = demarrer(() -> file.mettre(11));
        attendreEtat(producteur, Thread.State.WAITING);
        verifier(file.prendre() == 10, "Case pleine conservée");
        terminer(producteur);
        verifier(file.prendre() == 11, "Réveil du producteur sur file pleine");

        Thread attente = new Thread(() -> {
            try { file.prendre(); erreurs.add(new AssertionError("Attente non interrompue")); }
            catch (InterruptedException attendu) { /* Annulation attendue. */ }
        });
        attente.setDaemon(true);
        attente.start();
        attendreEtat(attente, Thread.State.WAITING);
        attente.interrupt();
        terminer(attente);
    }

    private static void buffer(int capacite) throws Exception {
        tp.tp6.exercice7.FileAttente<Integer> file = new tp.tp6.exercice7.FileAttente<>(capacite);
        List<Integer> recus = new ArrayList<>();
        Thread producteur = demarrer(() -> { for (int i = 0; i < 300; i++) file.mettre(i); });
        Thread consommateur = demarrer(() -> { for (int i = 0; i < 300; i++) recus.add(file.prendre()); });
        terminer(producteur);
        terminer(consommateur);
        verifier(recus.equals(IntStream.range(0, 300).boxed().toList()),
                "300 objets sans perte ni duplication, capacité " + capacite);
        verifier(file.getNombre() == 0, "Buffer vidé, capacité " + capacite);
    }

    private static void attentesBuffer() throws Exception {
        tp.tp6.exercice7.FileAttente<Integer> file = new tp.tp6.exercice7.FileAttente<>(1);
        file.mettre(1);
        Thread producteur = demarrer(() -> file.mettre(2));
        attendreEtat(producteur, Thread.State.WAITING);
        verifier(file.getNombre() == 1 && file.prendre() == 1, "Buffer plein préservé");
        terminer(producteur);
        verifier(file.prendre() == 2, "Producteur réveillé après prélèvement");
        AtomicInteger recu = new AtomicInteger();
        Thread consommateur = demarrer(() -> recu.set(file.prendre()));
        attendreEtat(consommateur, Thread.State.WAITING);
        file.mettre(3);
        terminer(consommateur);
        verifier(recu.get() == 3, "Consommateur réveillé après dépôt");

        boolean refuse = false;
        try { new tp.tp6.exercice7.FileAttente<Integer>(0); }
        catch (IllegalArgumentException attendu) { refuse = true; }
        verifier(refuse, "Capacité nulle refusée");

        Thread attente = new Thread(() -> {
            try { file.prendre(); erreurs.add(new AssertionError("Buffer non interrompu")); }
            catch (InterruptedException attendu) { /* Annulation attendue. */ }
        });
        attente.setDaemon(true);
        attente.start();
        attendreEtat(attente, Thread.State.WAITING);
        attente.interrupt();
        terminer(attente);
    }

    private static void interruptionCompteur() throws Exception {
        Compteur compteur = new Compteur("Interruptible", 0, 1, 10000, 100);
        compteur.setDaemon(true);
        compteur.start();
        attendreEtat(compteur, Thread.State.TIMED_WAITING);
        compteur.interrupt();
        terminer(compteur);
        verifier(compteur.isInterrupted() && compteur.getValeur() == 1, "Compteur annulé proprement");
    }

    private static Thread demarrer(Action action) {
        Thread thread = new Thread(() -> {
            try { action.executer(); } catch (Throwable e) { erreurs.add(e); }
        });
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private static void attendreEtat(Thread thread, Thread.State etat) throws Exception {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (thread.isAlive() && thread.getState() != etat && System.nanoTime() < limite) {
            Thread.sleep(1);
        }
        verifier(thread.getState() == etat, "État attendu : " + etat + ", obtenu : " + thread.getState());
    }

    private static void terminer(Thread thread) throws Exception {
        thread.join(5000);
        if (thread.isAlive()) thread.interrupt();
        verifier(!thread.isAlive(), "Thread non terminé");
    }

    private static void verifier(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        verifications++;
    }

    @FunctionalInterface
    private interface Action { void executer() throws Exception; }
}
