package tp.tp1.exercice2;

import java.util.Comparator;
import tp.tp1.exercice1.Livre;

public class ComparateurLivres implements Comparator<Livre> {
    @Override
    public int compare(Livre premier, Livre second) {
        int resultat = second.getAuteur().compareTo(premier.getAuteur());
        if (resultat == 0) {
            resultat = second.getTitre().compareTo(premier.getTitre());
        }
        return resultat;
    }
}
