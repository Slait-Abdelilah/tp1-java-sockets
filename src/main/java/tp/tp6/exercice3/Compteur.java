package tp.tp6.exercice3;

public class Compteur extends Thread {
    private int count;
    private final int inc;
    private final int delay;
    private final int nit;

    public Compteur(String nom, int init, int inc, int delay, int nit) {
        super(nom);
        if (delay < 0 || nit < 0) throw new IllegalArgumentException("Délai et itérations négatifs.");
        this.count = init;
        this.inc = inc;
        this.delay = delay;
        this.nit = nit;
    }

    @Override public void run() {
        try {
            for (int i = 0; i < nit; i++) {
                if (isInterrupted()) return;
                System.out.println(getName() + " : " + count);
                count += inc;
                // Une pause entre deux itérations, sans pause inutile après la dernière.
                if (i + 1 < nit) Thread.sleep(delay);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Lire après join(), qui garantit la visibilité des résultats. */
    public int getValeur() { return count; }
}
