package tp.tp5;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Locale;

public class Client {
    public static void main(String[] args) {
        try {
            String adresse = "localhost";
            int port = 1099;
            String operation = "solde";

            if (args.length > 0) {
                adresse = args[0];
            }
            if (args.length > 1) {
                port = Integer.parseInt(args[1]);
            }
            if (args.length > 2) {
                operation = args[2];
            }
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port invalide.");
            }
            if (!operation.equals("solde") && !operation.equals("crediter")
                    && !operation.equals("debiter")) {
                throw new IllegalArgumentException("Opérations : solde, crediter ou debiter.");
            }
            if ((operation.equals("solde") && args.length > 3)
                    || (!operation.equals("solde") && args.length != 4)) {
                throw new IllegalArgumentException("Usage : Client [hôte port [opération [montant]]]");
            }

            Registry registre = LocateRegistry.getRegistry(adresse, port);
            CompteDistant compte = (CompteDistant) registre.lookup("Compte");

            if (operation.equals("crediter")) {
                double montant = Double.parseDouble(args[3]);
                compte.crediter(montant);
                System.out.println("Crédit effectué.");
            } else if (operation.equals("debiter")) {
                double montant = Double.parseDouble(args[3]);
                compte.debiter(montant);
                System.out.println("Débit effectué.");
            }

            System.out.printf(Locale.ROOT, "Solde : %.2f DH%n", compte.lire_solde());
        } catch (Exception e) {
            System.err.println("Erreur client : " + e.getMessage());
            System.exit(1);
        }
    }
}
