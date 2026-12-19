package tp.tp6.exercice7;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int capacite = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        int nombre = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        int delaiProducteur = args.length > 2 ? Integer.parseInt(args[2]) : 1000;
        int delaiConsommateur = args.length > 3 ? Integer.parseInt(args[3]) : 1000;
        FileAttente<Integer> file = new FileAttente<>(capacite);
        Thread producteur = new Thread(new Producteur(file, nombre, delaiProducteur), "P1");
        Thread consommateur = new Thread(new Consommateur(file, nombre, delaiConsommateur), "C1");
        producteur.start();
        consommateur.start();
        producteur.join();
        consommateur.join();
        System.out.println("Échanges terminés : " + nombre + " ; objets restants : " + file.getNombre());
    }
}
