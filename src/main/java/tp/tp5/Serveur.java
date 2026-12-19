package tp.tp5;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Serveur {
    public static void main(String[] args) {
        try {
            int portRegistre = 1099;
            int portService = 1100;
            String adresse = "localhost";

            if (args.length > 0) {
                portRegistre = Integer.parseInt(args[0]);
            }
            if (args.length > 1) {
                portService = Integer.parseInt(args[1]);
            }
            if (args.length > 2) {
                adresse = args[2];
            }
            if (portRegistre < 1 || portRegistre > 65535
                    || portService < 1 || portService > 65535
                    || portRegistre == portService) {
                throw new IllegalArgumentException("Choisir deux ports différents entre 1 et 65535.");
            }

            // Adresse utilisée par les clients pour joindre le compte.
            System.setProperty("java.rmi.server.hostname", adresse);
            Registry registre = LocateRegistry.createRegistry(portRegistre);
            Compte compte = new Compte(15.50, portService);
            registre.rebind("Compte", compte);

            System.out.println("Serveur prêt : " + adresse + ":" + portRegistre);
            System.out.println("Compte enregistré ; port du service : " + portService);
            System.out.println("Solde initial : 15.50 DH");
            System.out.println("Attente des invocations des clients...");
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            System.exit(1);
        }
    }
}
