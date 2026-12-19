package tp.tp6.exercice7;

import java.util.concurrent.ThreadLocalRandom;

public class Producteur implements Runnable {
    private final FileAttente<Integer> file;
    private final int nombre;
    private final int delaiMax;

    public Producteur(FileAttente<Integer> file, int nombre, int delaiMax) {
        if (nombre < 0 || delaiMax < 0 || delaiMax > 1000) {
            throw new IllegalArgumentException("Nombre >= 0 et délai de 0 à 1000 ms requis.");
        }
        this.file = java.util.Objects.requireNonNull(file);
        this.nombre = nombre;
        this.delaiMax = delaiMax;
    }

    @Override public void run() {
        try {
            for (int i = 0; i < nombre; i++) {
                file.mettre(i);
                System.out.println("Producteur a déposé : " + i);
                Thread.sleep(ThreadLocalRandom.current().nextInt(delaiMax + 1));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
