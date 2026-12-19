package tp.tp1.exercice3;

import tp.tp1.exercice1.Livre;

public class Main {
    public static void main(String[] args) throws Exception {
        Etagere etagere = new Etagere(2);
        etagere.ajouter(new Livre("Java", "Amine", 120, 200));
        etagere.ajouter(new Livre("Collections", "Sara", 150, 250));
        System.out.print(etagere);
        System.out.println("Position de Java : " + etagere.chercherLivre("Java", "Amine"));
        System.out.println("Premier livre : " + etagere.getLivre(1));

        try {
            etagere.ajouter(new Livre());
        } catch (EtagerePleineException e) {
            System.out.println(e.getMessage());
        }

        etagere.enlever();
        etagere.enlever();
        try {
            etagere.enlever();
        } catch (EtagereVideException e) {
            System.out.println(e.getMessage());
        }
    }
}
