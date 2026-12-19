package tp.exercice3;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import tp.Commun;

/** Arguments : hôte port [âge nom]... ; plusieurs personnes par connexion. */
public class ClientPersonnes {
    public static void main(String[] args) throws Exception {
        String hote = Commun.hote(args);
        int port = Commun.port(args, 1);
        if (args.length > 2 && (args.length - 2) % 2 != 0) {
            throw new IllegalArgumentException("Usage : ClientPersonnes hôte port [âge nom]...");
        }
        String[] personnes = args.length > 2
                ? java.util.Arrays.copyOfRange(args, 2, args.length)
                : new String[] {"20", "Amine"};
        // Valider l'ensemble de la saisie avant toute connexion.
        for (int i = 0; i < personnes.length; i += 2) {
            if (Integer.parseInt(personnes[i]) < 0 || personnes[i + 1].isBlank()) {
                throw new IllegalArgumentException("Âge négatif ou nom vide.");
            }
        }
        try (Socket socket = Commun.connecter(hote, port);
             DataOutputStream sortie = new DataOutputStream(socket.getOutputStream());
             DataInputStream entree = new DataInputStream(socket.getInputStream())) {
            for (int i = 0; i < personnes.length; i += 2) {
                sortie.writeInt(Integer.parseInt(personnes[i]));
                sortie.writeUTF(personnes[i + 1]);
                sortie.flush();
                System.out.println("Personne : " + personnes[i + 1]
                        + " ; identifiant du client : " + entree.readInt());
            }
        }
    }
}
