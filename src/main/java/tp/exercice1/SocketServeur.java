package tp.exercice1;

import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import tp.Commun;

/** Reçoit une phrase, affiche son origine et accuse réception. */
public class SocketServeur {
    public static void main(String[] args) throws Exception {
        // Le premier argument est le port ; sans argument on utilise 10000.
        int port = Commun.port(args, 0);
        // Le socket d'écoute réserve le port jusqu'à la fin du bloc.
        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("PRET port=" + serveur.getLocalPort());
            // accept() bloque jusqu'à la connexion d'un client.
            try (Socket socket = serveur.accept()) {
                socket.setSoTimeout(15000);
                // Créer et vider la sortie avant l'entrée évite un blocage des en-têtes.
                try (ObjectOutputStream sortie = new ObjectOutputStream(socket.getOutputStream())) {
                    sortie.flush();
                    try (ObjectInputStream entree = new ObjectInputStream(socket.getInputStream())) {
                        entree.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                                "maxdepth=5;maxrefs=20;maxbytes=8192;java.lang.String;!*"));
                        // readObject() attend la phrase sérialisée du client.
                        Object message = entree.readObject();
                        if (!(message instanceof String phrase)) {
                            throw new IllegalArgumentException("Une chaîne est attendue.");
                        }
                        System.out.println("Reçu : " + phrase);
                        // Le port affiché ici est le port temporaire du client.
                        System.out.println("Origine : " + socket.getInetAddress().getHostAddress()
                                + ":" + socket.getPort());
                        // Envoyer l'accusé de réception et vider le tampon réseau.
                        sortie.writeObject("bien reçu");
                        sortie.flush();
                    }
                }
            }
        } // Les ressources sont fermées automatiquement, même en cas d'erreur.
    }
}
