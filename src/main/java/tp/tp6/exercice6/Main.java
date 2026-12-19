package tp.tp6.exercice6;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int nombre = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        FileAttente file = new FileAttente();
        Thread producteur = new Thread(new Producteur(file, nombre), "Producteur");
        Thread consommateur = new Thread(new Consommateur(file, nombre), "Consommateur");
        producteur.start();
        consommateur.start();
        producteur.join();
        consommateur.join();
        System.out.println("Échanges terminés : " + nombre);
    }
}
