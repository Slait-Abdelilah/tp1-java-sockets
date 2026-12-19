package tp;

import java.net.Socket;

/** Paramètres communs aux trois exercices. */
public final class Commun {
    private Commun() {}

    public static int port(String[] args, int index) {
        int port = args.length > index ? Integer.parseInt(args[index]) : 10000;
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Le port doit être compris entre 1 et 65535.");
        }
        return port;
    }

    public static String hote(String[] args) {
        return args.length > 0 ? args[0] : "localhost";
    }

    public static Socket connecter(String hote, int port) throws java.io.IOException {
        Socket socket = new Socket();
        try {
            socket.connect(new java.net.InetSocketAddress(hote, port), 5000);
            socket.setSoTimeout(15000);
            return socket;
        } catch (java.io.IOException e) {
            socket.close();
            throw e;
        }
    }
}
