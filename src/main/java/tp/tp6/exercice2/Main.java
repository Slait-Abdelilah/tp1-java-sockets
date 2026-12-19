package tp.tp6.exercice2;

/** Deux tâches concurrentes : lettres et nombres. */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Thread lettres = new Thread(new TacheLettres(), "Lettres");
        Thread nombres = new Thread(new TacheNombres(), "Nombres");
        lettres.start();
        nombres.start();
        lettres.join();
        nombres.join();
    }

    public static class TacheLettres implements Runnable {
        @Override public void run() {
            for (char lettre = 'a'; lettre <= 'z'; lettre++) System.out.println("Lettre : " + lettre);
        }
    }

    public static class TacheNombres implements Runnable {
        @Override public void run() {
            for (int nombre = 1; nombre <= 26; nombre++) System.out.println("Nombre : " + nombre);
        }
    }
}
