package tp.exercice2;

import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import tp.Commun;

/** Reçoit une voiture, la remplit puis renvoie son nouvel état. */
public class ServeurVoiture {
    public static void main(String[] args) throws Exception {
        int port = Commun.port(args, 0);
        int quantite = args.length > 1 ? Integer.parseInt(args[1]) : 50;
        if (quantite < 0) throw new IllegalArgumentException("Quantité négative.");
        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("PRET port=" + serveur.getLocalPort());
            try (Socket socket = serveur.accept()) {
                socket.setSoTimeout(15000);
                try (ObjectOutputStream sortie = new ObjectOutputStream(socket.getOutputStream())) {
                    sortie.flush();
                    try (ObjectInputStream entree = new ObjectInputStream(socket.getInputStream())) {
                        entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                                "maxdepth=5;maxrefs=20;maxbytes=8192;"
                                + "tp.exercice2.Voiture;java.lang.String;!*"));
                        Object objet = entree.readObject();
                        if (!(objet instanceof Voiture voiture)) {
                            throw new IllegalArgumentException("Une voiture est attendue.");
                        }
                        System.out.println("Avant : " + voiture);
                        voiture.setCarburant(quantite);
                        System.out.println("Après : " + voiture);
                        sortie.writeObject(voiture);
                        sortie.flush();
                    }
                }
            }
        }
    }
}
