package tp.tp3.exercice2;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import tp.tp3.Fenetres;

public class CompteurClics extends JPanel implements ActionListener {
    private int nombre;
    private final JLabel label = new JLabel("Nombre de clics : 0");
    private final JButton bouton = new JButton("Cliquer ici !");
    private final JTextArea zone = new JTextArea();

    public CompteurClics() {
        setLayout(new BorderLayout());
        zone.setEditable(false);
        add(label, BorderLayout.NORTH);
        add(new JScrollPane(zone), BorderLayout.CENTER);
        add(bouton, BorderLayout.SOUTH);
        bouton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        nombre++;
        label.setText("Nombre de clics : " + nombre);
        zone.append("Bonjour\n");
    }

    public int getNombre() { return nombre; }
    public JButton getBouton() { return bouton; }
    public JTextArea getZone() { return zone; }
    public JLabel getLabel() { return label; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                Fenetres.afficher("Compteur de clics", new CompteurClics(), 400, 300);
            }
        });
    }
}
