package tp.tp3.exercice5;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.*;
import tp.tp3.Fenetres;

public class Dessin extends JPanel {
    public Dessin() {
        setBackground(Color.YELLOW);
    }

    @Override
    protected void paintComponent(Graphics dessin) {
        super.paintComponent(dessin);
        dessin.setColor(Color.DARK_GRAY);
        dessin.drawLine(0, 5, 105, 65);
        dessin.fillOval(15, 20, 60, 60);
        dessin.drawRect(80, 85, 125, 135);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                Fenetres.afficher("Dessin avec Graphics", new Dessin(), 270, 280);
            }
        });
    }
}
