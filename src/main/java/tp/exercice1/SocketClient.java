package tp.exercice1;

import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import tp.Commun;

/** Envoie « ma première socket » puis affiche la réponse du serveur. */
public class SocketClient {
    public static void main(String[] args) throws Exception {
        // Arguments : nom/IP du serveur, port, puis éventuellement une phrase.
        String hote = Commun.hote(args);
        int port = Commun.port(args, 1);
        String phrase = args.length > 2 ? args[2] : "ma première socket";
        // La connexion TCP nécessite un serveur déjà à l'écoute.
        try (Socket socket = Commun.connecter(hote, port);
             ObjectOutputStream sortie = new ObjectOutputStream(socket.getOutputStream())) {
            sortie.flush(); // Transmettre l'en-tête de sérialisation.
            try (ObjectInputStream entree = new ObjectInputStream(socket.getInputStream())) {
                entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                        "maxdepth=5;maxrefs=20;maxbytes=8192;java.lang.String;!*"));
                sortie.writeObject(phrase); // Sérialiser et envoyer le message.
                sortie.flush();
                Object reponse = entree.readObject(); // Attendre l'accusé de réception.
                if (!(reponse instanceof String)) {
                    throw new IllegalArgumentException("Réponse inattendue.");
                }
                System.out.println("Reçu du serveur : " + reponse);
            }
        } // Fermer les flux ferme aussi la connexion.
    }
}
