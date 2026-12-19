package tp.tp6.exercice4;

import java.util.concurrent.ThreadLocalRandom;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== En étendant Thread ===");
        executer(new MonThread("Thread-1"), new MonThread("Thread-2"), new MonThread("Thread-3"));
        System.out.println("Fin méthode Thread");
        System.out.println("=== En implémentant Runnable ===");
        Runnable tache = new Tache();
        executer(new Thread(tache, "Runnable-1"), new Thread(tache, "Runnable-2"),
                new Thread(tache, "Runnable-3"));
        System.out.println("Fin méthode Runnable");
    }

    private static void executer(Thread... threads) throws InterruptedException {
        for (Thread thread : threads) thread.start();
        for (Thread thread : threads) thread.join();
    }

    private static void afficher() {
        try {
            for (int i = 1; i <= 20; i++) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(201)); // De 0 à 200 ms inclus.
                System.out.println(Thread.currentThread().getName() + " : " + i);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static class MonThread extends Thread {
        public MonThread(String nom) { super(nom); }
        @Override public void run() { afficher(); }
    }

    public static class Tache implements Runnable {
        @Override public void run() { afficher(); }
    }
}
