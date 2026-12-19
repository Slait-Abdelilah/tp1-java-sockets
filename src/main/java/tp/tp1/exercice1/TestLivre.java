package tp.tp1.exercice1;

public class TestLivre {
    public static void main(String[] args) {
        Livre vide = new Livre();
        Livre sansPrix = new Livre("Mon histoire", "Ali baba", 100);
        Livre complet = new Livre("Mon histoire", "Ali baba", 200, 100);
        vide.afficheToi();
        sansPrix.afficheToi();
        complet.afficheToi();

        sansPrix.setPrix(200);
        System.out.println("Livres égaux : " + sansPrix.equals(complet));
        System.out.println("Hash identiques : " + (sansPrix.hashCode() == complet.hashCode()));
    }
}
