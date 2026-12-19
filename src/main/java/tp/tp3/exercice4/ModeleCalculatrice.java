package tp.tp3.exercice4;

public class ModeleCalculatrice {
    private String ecran = "0";
    private double memoire;
    private String operation = "";
    private boolean nouvelleSaisie = true;

    public String getEcran() { return ecran; }

    public void appuyer(String touche) {
        if (touche.equals("C")) {
            effacer();
        } else if (touche.matches("[0-9]") || touche.equals(".")) {
            saisir(touche);
        } else if (touche.equals("=")) {
            if (!operation.isEmpty() && !nouvelleSaisie && !ecran.equals("Erreur")) {
                if (calculer()) {
                    operation = "";
                    nouvelleSaisie = true;
                }
            }
        } else if (touche.equals("+") || touche.equals("-") || touche.equals("*") || touche.equals("/")) {
            if (ecran.equals("Erreur")) return;
            if (!operation.isEmpty() && !nouvelleSaisie) {
                if (!calculer()) return;
            } else if (operation.isEmpty()) {
                memoire = Double.parseDouble(ecran);
            }
            operation = touche;
            nouvelleSaisie = true;
        } else {
            throw new IllegalArgumentException("Touche inconnue.");
        }
    }

    private void saisir(String touche) {
        if (ecran.equals("Erreur")) effacer();
        if (nouvelleSaisie) {
            ecran = touche.equals(".") ? "0." : touche;
            nouvelleSaisie = false;
        } else if (touche.equals(".")) {
            if (!ecran.contains(".")) ecran += ".";
        } else {
            ecran = ecran.equals("0") ? touche : ecran + touche;
        }
        if (!Double.isFinite(Double.parseDouble(ecran))) erreur();
    }

    private boolean calculer() {
        double valeur = Double.parseDouble(ecran);
        if (operation.equals("/") && valeur == 0) {
            erreur();
            return false;
        }
        double resultat = memoire;
        switch (operation) {
            case "+": resultat += valeur; break;
            case "-": resultat -= valeur; break;
            case "*": resultat *= valeur; break;
            case "/": resultat /= valeur; break;
            default: break;
        }
        if (!Double.isFinite(resultat)) {
            erreur();
            return false;
        }
        memoire = resultat;
        ecran = String.valueOf(resultat);
        if (ecran.endsWith(".0")) ecran = ecran.substring(0, ecran.length() - 2);
        return true;
    }

    private void erreur() {
        effacer();
        ecran = "Erreur";
    }

    private void effacer() {
        ecran = "0";
        memoire = 0;
        operation = "";
        nouvelleSaisie = true;
    }
}
