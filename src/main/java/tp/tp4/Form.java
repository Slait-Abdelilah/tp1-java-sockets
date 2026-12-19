package tp.tp4;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

public class Form extends JPanel implements ActionListener, ListSelectionListener {
    private final ExempleJdbc base;
    private final JTextField nom = new JTextField(20);
    private final JTextField prenom = new JTextField(20);
    private final JTextField age = new JTextField(20);
    private final JButton ajouter = new JButton("Ajouter");
    private final JButton afficher = new JButton("Afficher");
    private final JButton modifier = new JButton("Mise à jour");
    private final JButton supprimer = new JButton("Supprimer");
    private final JLabel message = new JLabel("Cliquer sur Afficher pour charger les personnes.");
    private final DefaultTableModel modele;
    private final JTable table;

    public Form(ExempleJdbc base) {
        this.base = base;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel champs = new JPanel(new GridLayout(3, 2, 5, 5));
        champs.add(new JLabel("Nom :"));
        champs.add(nom);
        champs.add(new JLabel("Prénom :"));
        champs.add(prenom);
        champs.add(new JLabel("Âge :"));
        champs.add(age);
        JPanel boutons = new JPanel(new GridLayout(2, 2, 5, 5));
        boutons.add(ajouter);
        boutons.add(afficher);
        boutons.add(modifier);
        boutons.add(supprimer);
        ajouter.addActionListener(this);
        afficher.addActionListener(this);
        modifier.addActionListener(this);
        supprimer.addActionListener(this);
        JPanel formulaire = new JPanel(new BorderLayout(5, 5));
        formulaire.add(champs, BorderLayout.CENTER);
        formulaire.add(boutons, BorderLayout.SOUTH);
        add(formulaire, BorderLayout.NORTH);

        modele = new DefaultTableModel(new String[] {"Num", "Nom", "Prénom", "Âge"}, 0) {
            @Override public boolean isCellEditable(int ligne, int colonne) { return false; }
        };
        table = new JTable(modele);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setColumnHeaderView(table.getTableHeader());
        add(defilement, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        try {
            Object source = evenement.getSource();
            if (source == ajouter) {
                base.ajouter(nom.getText(), prenom.getText(), Integer.parseInt(age.getText().trim()));
                charger();
                viderChamps();
                message.setText("Personne ajoutée.");
            } else if (source == afficher) {
                charger();
                message.setText(modele.getRowCount() + " personne(s).");
            } else {
                int ligne = table.getSelectedRow();
                if (ligne < 0) {
                    message.setText("Sélectionner une personne dans le tableau.");
                    return;
                }
                int num = (Integer) modele.getValueAt(ligne, 0);
                boolean succes;
                if (source == modifier) {
                    succes = base.modifier(num, nom.getText(), prenom.getText(),
                            Integer.parseInt(age.getText().trim()));
                } else {
                    succes = base.supprimer(num);
                }
                charger();
                viderChamps();
                message.setText(succes ? "Opération effectuée." : "Personne introuvable.");
            }
        } catch (NumberFormatException e) {
            message.setText("L'âge doit être un entier.");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        } catch (SQLException e) {
            message.setText("Erreur SQL : " + e.getMessage());
        }
    }

    public void charger() throws SQLException {
        ArrayList<Personne> personnes = base.recupererPersonnes();
        modele.setRowCount(0);
        for (Personne personne : personnes) {
            modele.addRow(new Object[] {personne.getNum(), personne.getNom(), personne.getPrenom(), personne.getAge()});
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent evenement) {
        if (evenement.getValueIsAdjusting()) return;
        int ligne = table.getSelectedRow();
        if (ligne >= 0) {
            nom.setText((String) modele.getValueAt(ligne, 1));
            prenom.setText((String) modele.getValueAt(ligne, 2));
            age.setText(String.valueOf(modele.getValueAt(ligne, 3)));
        }
    }

    private void viderChamps() {
        table.clearSelection();
        nom.setText("");
        prenom.setText("");
        age.setText("");
    }

    public JTextField getNom() { return nom; }
    public JTextField getPrenom() { return prenom; }
    public JTextField getAge() { return age; }
    public JButton getAjouter() { return ajouter; }
    public JButton getAfficher() { return afficher; }
    public JButton getModifier() { return modifier; }
    public JButton getSupprimer() { return supprimer; }
    public JTable getTable() { return table; }
    public String getMessage() { return message.getText(); }
}
