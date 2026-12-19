package tp.exercice3;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.net.ServerSocket;
import java.net.Socket;
import tp.Commun;

/** Attribue un identifiant à chaque connexion cliente, dans l'ordre d'arrivée. */
public class ServeurPersonnes {
    public static void main(String[] args) throws Exception {
        int port = Commun.port(args, 0);
        // 0 signifie que le serveur reste actif sans limite de clients.
        int limite = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        if (limite < 0) throw new IllegalArgumentException("Limite négative.");
        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("PRET port=" + serveur.getLocalPort());
            for (int id = 1; limite == 0 || id <= limite; id++) {
                try (Socket socket = serveur.accept()) {
                    socket.setSoTimeout(15000);
                    try (DataInputStream entree = new DataInputStream(socket.getInputStream());
                         DataOutputStream sortie = new DataOutputStream(socket.getOutputStream())) {
                        while (true) {
                            // La fin du flux avant un nouvel âge termine la session.
                            int age;
                            try { age = entree.readInt(); }
                            catch (EOFException fin) { break; }
                            String nom = entree.readUTF();
                            if (age < 0 || nom.isBlank()) {
                                throw new IllegalArgumentException("Personne invalide.");
                            }
                            System.out.println("Client " + id + " : " + nom + ", " + age + " ans");
                            sortie.writeInt(id);
                            sortie.flush();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Session " + id + " interrompue : " + e.getMessage());
                }
            }
        }
    }
}
