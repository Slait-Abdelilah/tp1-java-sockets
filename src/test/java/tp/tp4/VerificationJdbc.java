package tp.tp4;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

public class VerificationJdbc {
    private static int nombre;

    public static void main(String[] args) throws Exception {
        final ExempleJdbc base;
        if (args.length == 0) {
            Class.forName("org.h2.Driver");
            base = new ExempleJdbc("jdbc:h2:mem:tp4;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        } else {
            if (!args[0].matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/tp4_test(?:\\?.*)?")) {
                throw new IllegalArgumentException("Les essais externes exigent une base locale nommée tp4_test.");
            }
            base = new ExempleJdbc(args[0], "root", "");
        }
        base.loadDriver();
        initialiser(base);
        verifier(base.recupererPersonnes().size() == 3, "Trois personnes initiales");
        ArrayList<Personne> personnes = base.recupererPersonnes();
        verifier(personnes.get(0).getAge() == 20 && personnes.get(2).getAge() == 25, "Tri par âge");

        int identifiant = base.ajouter("O'Neil", "Élodie", 30);
        verifier(identifiant > 0 && base.recupererPersonnes().size() == 4, "Insertion avec apostrophe");
        verifier(base.modifier(identifiant, "Modifié", "Prénom", 18), "Mise à jour");
        verifier(base.recupererPersonnes().get(0).getNum() == identifiant, "Mise à jour visible");
        verifier(base.supprimer(identifiant) && base.recupererPersonnes().size() == 3, "Suppression");
        verifier(!base.supprimer(identifiant), "Suppression d'une ligne absente");
        boolean refuse = false;
        try { base.ajouter(" ", "Sara", 20); } catch (IllegalArgumentException e) { refuse = true; }
        verifier(refuse, "Nom vide refusé");
        refuse = false;
        try { base.ajouter("Nom", "Sara", -1); } catch (IllegalArgumentException e) { refuse = true; }
        verifier(refuse, "Âge négatif refusé");

        String texte = "x'); DELETE FROM personne; --";
        int idTexte = base.ajouter(texte, "Test", 21);
        verifier(base.recupererPersonnes().size() == 4, "Paramètre SQL traité comme texte");
        verifier(base.supprimer(idTexte), "Suppression de la donnée de test");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try { testerFormulaire(base); }
                catch (Exception e) { throw new RuntimeException(e); }
            }
        });
        System.out.println("SUCCES TP4 : " + nombre + " verifications.");
    }

    private static void initialiser(ExempleJdbc base) throws Exception {
        InputStream ressource = VerificationJdbc.class.getResourceAsStream("/tp4/schema.sql");
        if (ressource == null) throw new IOException("Script SQL manquant.");
        String script;
        try (ressource) {
            script = new String(ressource.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection connexion = base.newConnection();
             Statement instruction = connexion.createStatement()) {
            for (String sql : script.split(";")) {
                sql = sql.trim();
                if (sql.isEmpty() || sql.startsWith("CREATE DATABASE") || sql.startsWith("USE ")) continue;
                instruction.execute(sql);
            }
        }
    }

    private static void testerFormulaire(ExempleJdbc base) throws Exception {
        Form formulaire = new Form(base);
        formulaire.getAfficher().doClick(0);
        verifier(formulaire.getTable().getRowCount() == 3, "Bouton Afficher");
        formulaire.getNom().setText("Test formulaire");
        formulaire.getPrenom().setText("Sara");
        formulaire.getAge().setText("19");
        formulaire.getAjouter().doClick(0);
        verifier(formulaire.getTable().getRowCount() == 4 && formulaire.getMessage().equals("Personne ajoutée."),
                "Bouton Ajouter");

        int ligne = -1;
        for (int i = 0; i < formulaire.getTable().getRowCount(); i++) {
            if (formulaire.getTable().getValueAt(i, 1).equals("Test formulaire")) ligne = i;
        }
        verifier(ligne >= 0, "Personne ajoutée présente");
        formulaire.getTable().setRowSelectionInterval(ligne, ligne);
        verifier(formulaire.getNom().getText().equals("Test formulaire"), "Sélection remplit les champs");
        formulaire.getAge().setText("18");
        formulaire.getModifier().doClick(0);
        verifier(base.recupererPersonnes().get(0).getAge() == 18, "Bouton Mise à jour");

        formulaire.getTable().setRowSelectionInterval(0, 0);
        formulaire.getSupprimer().doClick(0);
        verifier(formulaire.getTable().getRowCount() == 3, "Bouton Supprimer");
        formulaire.getModifier().doClick(0);
        verifier(formulaire.getMessage().startsWith("Sélectionner"), "Sélection obligatoire");
        formulaire.getNom().setText("Test");
        formulaire.getPrenom().setText("Test");
        formulaire.getAge().setText("abc");
        formulaire.getAjouter().doClick(0);
        verifier(formulaire.getMessage().contains("entier") && base.recupererPersonnes().size() == 3,
                "Âge invalide signalé sans insertion");

        formulaire.getAge().setText("20");
        formulaire.getAfficher().doClick(0);
        formulaire.setSize(630, 410);
        disposer(formulaire);
        BufferedImage image = new BufferedImage(630, 410, BufferedImage.TYPE_INT_RGB);
        Graphics dessin = image.getGraphics();
        formulaire.paint(dessin);
        dessin.dispose();
        File dossier = new File("target/tp4-verification");
        if (!dossier.isDirectory() && !dossier.mkdirs()) throw new IOException("Dossier indisponible.");
        ImageIO.write(image, "png", new File(dossier, "formulaire.png"));
    }

    private static void disposer(Container composant) {
        composant.doLayout();
        for (Component enfant : composant.getComponents()) {
            if (enfant instanceof Container) disposer((Container) enfant);
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        nombre++;
    }
}
