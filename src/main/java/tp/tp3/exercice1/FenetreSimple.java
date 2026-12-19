package tp.tp3.exercice1;

import java.awt.Color;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import tp.tp3.Fenetres;

public class FenetreSimple extends JPanel {
    public FenetreSimple() {
        setBackground(Color.YELLOW);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                Fenetres.afficher("Bonjour les Swing", new FenetreSimple(), 400, 220);
            }
        });
    }
}
