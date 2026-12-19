package tp.tp6.exercice5;

/** Toutes les opérations composées utilisent le verrou de ce compte partagé. */
public class Compte {
    private int solde = 200;

    public synchronized int getSolde() { return solde; }

    public synchronized void retirer(int montant) {
        if (montant <= 0) throw new IllegalArgumentException("Montant non positif.");
        if (montant > solde) throw new IllegalStateException("Solde insuffisant.");
        solde -= montant;
    }
}
