package tp.tp1.exercice4;

import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) {
        Ouvrage java = new Ouvrage("Java", 100, 200);
        Ouvrage copie = new Ouvrage("Java", 100, 300);
        Ouvrage reseau = new Ouvrage("Réseau", 150, 250);
        Ouvrage collections = new Ouvrage("Collections", 100, 180);

        HashSet<Ouvrage> ensemble = new HashSet<>();
        ensemble.add(java);
        ensemble.add(copie);
        ensemble.add(reseau);
        ensemble.add(collections);
        System.out.println("HashSet sans doublon : " + ensemble.size());
        for (Ouvrage ouvrage : ensemble) {
            System.out.println(ouvrage);
        }

        TreeSet<Ouvrage> tries = new TreeSet<>();
        tries.addAll(ensemble);
        System.out.println("TreeSet trié par prix puis titre :");
        for (Ouvrage ouvrage : tries) {
            System.out.println(ouvrage);
        }

        TreeMap<Ouvrage, Integer> pages = new TreeMap<>();
        for (Ouvrage ouvrage : tries) {
            pages.put(ouvrage, ouvrage.getNbPages());
        }
        System.out.println("TreeMap :");
        for (Map.Entry<Ouvrage, Integer> entree : pages.entrySet()) {
            System.out.println(entree.getKey() + " -> " + entree.getValue() + " pages");
        }
    }
}
