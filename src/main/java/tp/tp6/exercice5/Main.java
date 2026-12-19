package tp.tp6.exercice5;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Compte compte = new Compte();
        Tache job = new Tache(compte);
        Thread p1 = new Thread(job, "P1");
        Thread p2 = new Thread(job, "P2");
        p1.start();
        p2.start();
        p1.join();
        p2.join();
        System.out.println("Solde final : " + compte.getSolde() + " DH");
    }
}
