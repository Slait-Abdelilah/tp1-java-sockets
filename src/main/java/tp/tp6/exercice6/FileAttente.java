package tp.tp6.exercice6;

/** File d'une seule case, protégée par un moniteur. */
public class FileAttente {
    private int valeur;
    private boolean pleine;

    public synchronized void mettre(int valeur) throws InterruptedException {
        while (pleine) wait(); // Réévaluer la condition après chaque réveil.
        this.valeur = valeur;
        pleine = true;
        System.out.println("Mis : " + valeur);
        notifyAll();
    }

    public synchronized int prendre() throws InterruptedException {
        while (!pleine) wait();
        int resultat = valeur;
        pleine = false;
        System.out.println("Pris : " + resultat);
        notifyAll();
        return resultat;
    }
}
