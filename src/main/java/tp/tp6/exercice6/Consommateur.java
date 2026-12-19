package tp.tp6.exercice6;

public class Consommateur implements Runnable {
    private final FileAttente file;
    private final int nombre;

    public Consommateur(FileAttente file, int nombre) {
        if (nombre < 0) throw new IllegalArgumentException("Nombre négatif.");
        this.file = java.util.Objects.requireNonNull(file);
        this.nombre = nombre;
    }

    @Override public void run() {
        try {
            for (int i = 0; i < nombre; i++) file.prendre();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
