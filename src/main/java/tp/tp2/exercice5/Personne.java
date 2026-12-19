package tp.tp2.exercice5;

import java.io.Serializable;

public class Personne implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nom;
    private final String prenom;
    private final int age;

    public Personne(String nom, String prenom, int age) {
        if (nom == null || prenom == null || age < 0) {
            throw new IllegalArgumentException("Personne invalide.");
        }
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
    }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public int getAge() { return age; }

    @Override
    public String toString() {
        return prenom + " " + nom + ", " + age + " ans";
    }
}
