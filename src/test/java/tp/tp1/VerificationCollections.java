package tp.tp1;

import java.util.Arrays;
import java.util.HashSet;
import java.util.TreeMap;
import java.util.TreeSet;
import tp.tp1.exercice1.Livre;
import tp.tp1.exercice2.ComparateurLivres;
import tp.tp1.exercice3.Etagere;
import tp.tp1.exercice3.EtagerePleineException;
import tp.tp1.exercice3.EtagereVideException;
import tp.tp1.exercice4.Ouvrage;

public class VerificationCollections {
    private static int nombre;

    public static void main(String[] args) throws Exception {
        Livre livre = new Livre("Java", "Sara", 200);
        verifier(livre.getPrix() == 0 && livre.toString().contains("Prix pas encore donné"), "Prix absent");
        livre.setPrix(100);
        Livre copie = new Livre("Java", "Sara", 100, 200);
        verifier(livre.equals(copie) && livre.hashCode() == copie.hashCode(), "Égalité des livres");
        verifier(!livre.equals(null) && !livre.equals("Java"), "Égalité avec un autre type");
        verifier(new Livre().getNbPages() == 0, "Constructeur par défaut");
        copie.setTitre("Réseau");
        copie.setAuteur("Amine");
        copie.setNbPages(250);
        verifier(copie.getTitre().equals("Réseau") && copie.getAuteur().equals("Amine")
                && copie.getNbPages() == 250, "Modificateurs");
        boolean refuse = false;
        try { livre.setPrix(-1); } catch (IllegalArgumentException e) { refuse = true; }
        verifier(refuse && livre.getPrix() == 100, "Prix négatif refusé");

        Livre[] premier = tp.tp1.exercice2.Main.creerLivres();
        Livre[] second = premier.clone();
        Arrays.sort(premier);
        Arrays.sort(second, new ComparateurLivres());
        verifier(premier.length == 150 && Arrays.equals(premier, second), "Deux tris identiques sur 150 livres");
        for (int i = 1; i < premier.length; i++) {
            int auteurs = premier[i - 1].getAuteur().compareTo(premier[i].getAuteur());
            verifier(auteurs >= 0 && (auteurs != 0
                    || premier[i - 1].getTitre().compareTo(premier[i].getTitre()) >= 0), "Ordre décroissant");
        }

        Etagere etagere = new Etagere(2);
        etagere.ajouter(livre);
        etagere.ajouter(new Livre("Java", "Sara", 120, 100));
        verifier(etagere.chercherLivre("Java", "Sara") == 1, "Première occurrence");
        verifier(etagere.chercherLivre("Absent", "Sara") == 0, "Livre absent");
        verifier(etagere.getLivre(1) == livre, "Position commençant à 1");
        refuse = false;
        try { etagere.ajouter(copie); } catch (EtagerePleineException e) { refuse = true; }
        verifier(refuse && etagere.getNombre() == 2, "Étagère pleine");
        verifier(etagere.retirer(1) == livre && etagere.getNombre() == 1
                && etagere.getLivre(1).getPrix() == 120, "Retrait et décalage");
        etagere.enlever();
        refuse = false;
        try { etagere.enlever(); } catch (EtagereVideException e) { refuse = true; }
        verifier(refuse, "Étagère vide");
        refuse = false;
        try { etagere.getLivre(0); } catch (IndexOutOfBoundsException e) { refuse = true; }
        verifier(refuse, "Position invalide");

        Ouvrage a = new Ouvrage("Java", 100, 200);
        Ouvrage b = new Ouvrage("Java", 100, 300);
        Ouvrage c = new Ouvrage("Réseau", 100, 250);
        HashSet<Ouvrage> hash = new HashSet<>();
        hash.add(a);
        hash.add(b);
        hash.add(c);
        verifier(hash.size() == 2 && a.hashCode() == b.hashCode(), "HashSet : égalité titre et prix");
        TreeSet<Ouvrage> arbre = new TreeSet<>();
        arbre.addAll(hash);
        verifier(arbre.size() == 2 && arbre.first().equals(a), "TreeSet conserve les titres de même prix");
        TreeMap<Ouvrage, Integer> map = new TreeMap<>();
        map.put(a, 200);
        map.put(b, 300);
        map.put(c, 250);
        verifier(map.size() == 2 && map.get(a) == 300, "TreeMap met à jour une clé égale");
        verifier(a.compareTo(b) == 0 && a.equals(b), "Ordre cohérent avec equals");
        System.out.println("SUCCES TP1 : " + nombre + " verifications.");
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        nombre++;
    }
}
