package tp.tp4;

public class Personne {
    private final int num;
    private final String nom;
    private final String prenom;
    private final int age;

    public Personne(int num, String nom, String prenom, int age) {
        this.num = num;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
    }

    public int getNum() { return num; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public int getAge() { return age; }
}
