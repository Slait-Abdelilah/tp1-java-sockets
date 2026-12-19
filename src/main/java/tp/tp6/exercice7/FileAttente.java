package tp.tp6.exercice7;

import java.util.Objects;

/** Buffer circulaire FIFO borné, contenant réellement les objets déposés. */
public class FileAttente<T> {
    private final Object[] elements;
    private int premier;
    private int dernier;
    private int nombre;

    public FileAttente(int capacite) {
        if (capacite <= 0) throw new IllegalArgumentException("Capacité non positive.");
        elements = new Object[capacite];
    }

    public synchronized void mettre(T objet) throws InterruptedException {
        Objects.requireNonNull(objet);
        while (nombre == elements.length) wait();
        elements[dernier] = objet;
        dernier = (dernier + 1) % elements.length;
        nombre++;
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    public synchronized T prendre() throws InterruptedException {
        while (nombre == 0) wait();
        T objet = (T) elements[premier];
        elements[premier] = null; // Libérer la référence après consommation.
        premier = (premier + 1) % elements.length;
        nombre--;
        notifyAll();
        return objet;
    }

    public synchronized int getNombre() { return nombre; }
    public int getCapacite() { return elements.length; }
}
