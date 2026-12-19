package tp.tp3;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import tp.tp3.exercice1.FenetreSimple;
import tp.tp3.exercice2.CompteurClics;
import tp.tp3.exercice3.Decouverte;
import tp.tp3.exercice4.Calculatrice;
import tp.tp3.exercice4.ModeleCalculatrice;
import tp.tp3.exercice5.Dessin;
import tp.tp3.exercice6.ImagePanneau;

public class VerificationSwing {
    private static int nombre;

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try { tester(); }
                catch (Exception e) { throw new RuntimeException(e); }
            }
        });
        System.out.println("SUCCES TP3 : " + nombre + " verifications.");
    }

    private static void tester() throws Exception {
        verifier(new FenetreSimple().getBackground().equals(Color.YELLOW), "Fond jaune");
        CompteurClics clics = new CompteurClics();
        clics.getBouton().doClick(0);
        clics.getBouton().doClick(0);
        verifier(clics.getNombre() == 2 && clics.getLabel().getText().endsWith("2"), "Compteur de clics");
        verifier(clics.getZone().getText().equals("Bonjour\nBonjour\n"), "Messages ajoutés");
        verifier(clics.getComponent(1) instanceof JScrollPane, "Barres de défilement");
        Decouverte decouverte = new Decouverte();
        verifier(!decouverte.getBouton().isEnabled(), "Bouton désactivé");
        verifier(decouverte.getBouton().getToolTipText() != null, "Bulle d'aide");
        verifier(!decouverte.getChamp().isEditable() && decouverte.getChamp().getBorder() != null,
                "Champ non éditable avec bordure");
        verifier(decouverte.getZone().getCursor().getType() == Cursor.DEFAULT_CURSOR, "Curseur flèche");

        calcul("2 + 3 =", "5");
        calcul("8 - 3 =", "5");
        calcul("4 * 3 =", "12");
        calcul("8 / 2 =", "4");
        calcul("2 + 3 + 4 =", "9");
        calcul("2 + 3 * 4 =", "20");
        calcul("0 . 5 + 1 . 5 =", "2");
        calcul("2 + * 3 =", "6");
        calcul("8 / 0 =", "Erreur");
        calcul("8 / 0 = 2 + 3 =", "5");
        calcul("2 + 3 = + 4 =", "9");
        calcul("2 + 3 = = =", "5");
        calcul("1 . . 5 + 0 . 5 =", "2");
        calcul("9 + 2 C", "0");
        calcul("0 - 5 =", "-5");

        Calculatrice calculatrice = new Calculatrice();
        calculatrice.getBouton("2").doClick(0);
        calculatrice.getBouton("+").doClick(0);
        calculatrice.getBouton("3").doClick(0);
        calculatrice.getBouton("=").doClick(0);
        verifier(calculatrice.getAffichage().equals("5"), "Événements des boutons");

        BufferedImage dessin = peindre(new Dessin(), 250, 240);
        verifier(dessin.getRGB(240, 230) == Color.YELLOW.getRGB(), "Fond du dessin");
        verifier(dessin.getRGB(40, 40) == Color.DARK_GRAY.getRGB(), "Disque dessiné");
        verifier(dessin.getRGB(80, 100) == Color.DARK_GRAY.getRGB(), "Rectangle dessiné");
        BufferedImage phare = peindre(new ImagePanneau(), 262, 294);
        verifier(phare.getRGB(100, 10) != Color.WHITE.getRGB(), "Image chargée et dessinée");

        File dossier = new File("target/tp3-verification");
        if (!dossier.isDirectory() && !dossier.mkdirs()) throw new java.io.IOException("Dossier indisponible.");
        ImageIO.write(dessin, "png", new File(dossier, "dessin.png"));
        ImageIO.write(phare, "png", new File(dossier, "phare.png"));
        ImageIO.write(peindre(clics, 400, 300), "png", new File(dossier, "clics.png"));
        ImageIO.write(peindre(calculatrice, 310, 320), "png", new File(dossier, "calculatrice.png"));
        ImageIO.write(peindre(decouverte, 480, 310), "png", new File(dossier, "decouverte.png"));
    }

    private static void calcul(String touches, String attendu) {
        ModeleCalculatrice modele = new ModeleCalculatrice();
        for (String touche : touches.split(" ")) modele.appuyer(touche);
        verifier(modele.getEcran().equals(attendu), "Calcul : " + touches + " -> " + modele.getEcran());
    }

    private static BufferedImage peindre(JPanel panneau, int largeur, int hauteur) {
        panneau.setSize(largeur, hauteur);
        disposer(panneau);
        BufferedImage image = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics dessin = image.getGraphics();
        panneau.paint(dessin);
        dessin.dispose();
        return image;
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
