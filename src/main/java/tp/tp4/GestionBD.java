package tp.tp4;

import javax.swing.*;

public class GestionBD {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                ExempleJdbc base = new ExempleJdbc();
                try {
                    base.loadDriver();
                    JFrame fenetre = new JFrame("Formulaire — Gestion des personnes");
                    fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    fenetre.setContentPane(new Form(base));
                    fenetre.setSize(650, 450);
                    fenetre.setLocationRelativeTo(null);
                    fenetre.setVisible(true);
                } catch (ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(null, "Pilote MySQL introuvable.");
                }
            }
        });
    }
}
