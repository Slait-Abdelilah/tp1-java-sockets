package tp.tp6.exercice3;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Compteur croissant = new Compteur("Croissant", 0, 1, 30, 10);
        Compteur decroissant = new Compteur("Décroissant", 0, -1, 100, 10);
        croissant.start();
        decroissant.start();
        croissant.join();
        decroissant.join();
        System.out.println("Valeurs finales : " + croissant.getValeur() + ", " + decroissant.getValeur());
    }
}
