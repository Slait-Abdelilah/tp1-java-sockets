package tp.exercice2;

import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import tp.Commun;

public class ClientVoiture {
    public static void main(String[] args) throws Exception {
        String hote = Commun.hote(args);
        int port = Commun.port(args, 1);
        String type = args.length > 2 ? args[2] : "Berline";
        String model = args.length > 3 ? args[3] : "Renault";
        Voiture voiture = new Voiture(type, model);
        System.out.println("Avant envoi : " + voiture);
        try (Socket socket = Commun.connecter(hote, port);
             ObjectOutputStream sortie = new ObjectOutputStream(socket.getOutputStream())) {
            sortie.flush();
            try (ObjectInputStream entree = new ObjectInputStream(socket.getInputStream())) {
                entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                        "maxdepth=5;maxrefs=20;maxbytes=8192;"
                        + "tp.exercice2.Voiture;java.lang.String;!*"));
                sortie.writeObject(voiture);
                sortie.flush();
                Object reponse = entree.readObject();
                if (!(reponse instanceof Voiture resultat)) {
                    throw new IllegalArgumentException("Une voiture est attendue.");
                }
                System.out.println("Après retour : " + resultat);
            }
        }
    }
}
