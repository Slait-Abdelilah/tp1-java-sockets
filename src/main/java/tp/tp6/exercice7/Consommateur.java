package tp.tp6.exercice7;

import java.util.concurrent.ThreadLocalRandom;

public class Consommateur implements Runnable {
    private final FileAttente<Integer> file;
    private final int nombre;
    private final int delaiMax;

    public Consommateur(FileAttente<Integer> file, int nombre, int delaiMax) {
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
                int valeur = file.prendre();
                System.out.println("Consommateur a prélevé : " + valeur);
                Thread.sleep(ThreadLocalRandom.current().nextInt(delaiMax + 1));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
