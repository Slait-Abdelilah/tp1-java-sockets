package tp.tp6.exercice5;

public class Tache implements Runnable {
    private final Compte compte;
    private final int delai;

    public Tache(Compte compte) { this(compte, 500); }

    public Tache(Compte compte, int delai) {
        if (delai < 0) throw new IllegalArgumentException("Délai négatif.");
        this.compte = java.util.Objects.requireNonNull(compte);
        this.delai = delai;
    }

    public boolean effectuerRetrait(int montant) throws InterruptedException {
        if (montant <= 0) throw new IllegalArgumentException("Montant non positif.");
        // Verrouiller le compte protège l'ensemble vérification + pause + retrait.
        synchronized (compte) {
            if (compte.getSolde() < montant) {
                System.out.println(Thread.currentThread().getName() + " : solde insuffisant");
                return false;
            }
            Thread.sleep(delai); // sleep conserve le verrou, contrairement à wait.
            compte.retirer(montant);
            System.out.println(Thread.currentThread().getName() + " retire " + montant
                    + " DH ; solde = " + compte.getSolde());
            return true;
        }
    }

    @Override public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                if (Thread.currentThread().isInterrupted()) return;
                effectuerRetrait(20);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
