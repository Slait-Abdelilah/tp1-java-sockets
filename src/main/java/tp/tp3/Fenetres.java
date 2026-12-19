package tp.tp3;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Fenetres {
    public static void afficher(String titre, JPanel panneau, int largeur, int hauteur) {
        JFrame fenetre = new JFrame(titre);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setContentPane(panneau);
        fenetre.setSize(largeur, hauteur);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    }
}
