package tp.tp3.exercice3;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import javax.swing.*;
import tp.tp3.Fenetres;

public class Decouverte extends JPanel {
    private final JButton bouton = new JButton("Cliquer ici !");
    private final JTextField champ = new JTextField("Ici une zone de saisie");
    private final JTextArea zone = new JTextArea("Ici une zone de texte !");

    public Decouverte() {
        setLayout(new BorderLayout());
        bouton.setToolTipText("Ce bouton est désactivé pour l'exercice.");
        bouton.setEnabled(false);
        bouton.setForeground(Color.RED);
        bouton.setBackground(Color.YELLOW);
        bouton.setOpaque(true);
        champ.setEditable(false);
        champ.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
        zone.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
        zone.setCursor(Cursor.getDefaultCursor());
        add(bouton, BorderLayout.NORTH);
        add(new JScrollPane(zone), BorderLayout.CENTER);
        add(champ, BorderLayout.SOUTH);
    }

    public JButton getBouton() { return bouton; }
    public JTextField getChamp() { return champ; }
    public JTextArea getZone() { return zone; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                Fenetres.afficher("Découverte", new Decouverte(), 500, 350);
            }
        });
    }
}
