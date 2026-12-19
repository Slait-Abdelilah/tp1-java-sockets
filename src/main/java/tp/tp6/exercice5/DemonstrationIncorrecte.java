package tp.tp6.exercice5;

/** Contre-exemple pédagogique : vérification et retrait non atomiques. */
public class DemonstrationIncorrecte {
    private static class CompteIncorrect {
        // volatile donne de la visibilité, mais ne rend pas le scénario atomique.
        private volatile int solde = 200;
        void retirer(int montant) { solde -= montant; }
    }

    public static void main(String[] args) throws InterruptedException {
        CompteIncorrect compte = new CompteIncorrect();
        Runnable job = () -> {
            try {
                for (int i = 0; i < 10; i++) {
                    if (compte.solde >= 20) {
                        Thread.sleep(500);
                        compte.retirer(20);
                        System.out.println(Thread.currentThread().getName()
                                + " retire 20 DH ; solde = " + compte.solde);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread p1 = new Thread(job, "P1");
        Thread p2 = new Thread(job, "P2");
        p1.start();
        p2.start();
        p1.join();
        p2.join();
        System.out.println("Solde final non garanti : " + compte.solde + " DH");
    }
}
