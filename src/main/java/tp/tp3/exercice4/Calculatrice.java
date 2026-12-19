package tp.tp3.exercice4;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import tp.tp3.Fenetres;

public class Calculatrice extends JPanel implements ActionListener {
    private final ModeleCalculatrice modele = new ModeleCalculatrice();
    private final JLabel ecran = new JLabel("0", SwingConstants.RIGHT);
    private final JButton[] boutons = new JButton[17];

    public Calculatrice() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ecran.setFont(new Font("Arial", Font.BOLD, 24));
        ecran.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        ecran.setPreferredSize(new Dimension(250, 40));
        add(ecran, BorderLayout.NORTH);
        JPanel chiffres = new JPanel(new GridLayout(4, 3, 5, 5));
        JPanel operations = new JPanel(new GridLayout(5, 1, 5, 5));
        String[] touches = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "=",
                "C", "+", "-", "*", "/"};
        for (int i = 0; i < touches.length; i++) {
            boutons[i] = new JButton(touches[i]);
            boutons[i].addActionListener(this);
            if (i < 12) chiffres.add(boutons[i]);
            else operations.add(boutons[i]);
        }
        boutons[12].setForeground(Color.RED);
        add(chiffres, BorderLayout.CENTER);
        add(operations, BorderLayout.EAST);
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        JButton bouton = (JButton) evenement.getSource();
        modele.appuyer(bouton.getText());
        ecran.setText(modele.getEcran());
    }

    public JButton getBouton(String touche) {
        for (JButton bouton : boutons) {
            if (bouton.getText().equals(touche)) return bouton;
        }
        throw new IllegalArgumentException("Touche inconnue.");
    }

    public String getAffichage() { return ecran.getText(); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                Fenetres.afficher("Calculette", new Calculatrice(), 330, 360);
            }
        });
    }
}
