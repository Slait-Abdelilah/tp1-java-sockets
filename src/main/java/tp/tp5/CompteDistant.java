package tp.tp5;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CompteDistant extends Remote {
    void debiter(double montant) throws RemoteException;
    void crediter(double montant) throws RemoteException;
    double lire_solde() throws RemoteException;
}
