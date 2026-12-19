package tp.tp1.exercice3;

import tp.tp1.exercice1.Livre;

public class Etagere {
    private final Livre[] livres;
    private int nombre;

    public Etagere() {
        this(10);
    }

    public Etagere(int capacite) {
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive.");
        }
        livres = new Livre[capacite];
    }

    public void ajouter(Livre livre) throws EtagerePleineException {
        if (nombre == livres.length) throw new EtagerePleineException();
        if (livre == null) throw new IllegalArgumentException("Livre manquant.");
        livres[nombre] = livre;
        nombre++;
    }

    // Les positions commencent à 1.
    public Livre getLivre(int position) {
        verifierPosition(position);
        return livres[position - 1];
    }

    public int chercherLivre(String titre, String auteur) {
        for (int i = 0; i < nombre; i++) {
            if (livres[i].getTitre().equals(titre) && livres[i].getAuteur().equals(auteur)) {
                return i + 1;
            }
        }
        return 0;
    }

    public Livre enlever() throws EtagereVideException {
        return retirer(nombre);
    }

    public Livre retirer(int position) throws EtagereVideException {
        if (nombre == 0) throw new EtagereVideException();
        verifierPosition(position);
        Livre retire = livres[position - 1];
        for (int i = position - 1; i < nombre - 1; i++) {
            livres[i] = livres[i + 1];
        }
        nombre--;
        livres[nombre] = null;
        return retire;
    }

    public int getNombre() { return nombre; }
    public int getCapacite() { return livres.length; }

    private void verifierPosition(int position) {
        if (position < 1 || position > nombre) {
            throw new IndexOutOfBoundsException("Position invalide.");
        }
    }

    @Override
    public String toString() {
        StringBuilder texte = new StringBuilder();
        for (int i = 0; i < nombre; i++) {
            texte.append(i + 1).append(". ").append(livres[i]).append(System.lineSeparator());
        }
        return texte.toString();
    }
}
