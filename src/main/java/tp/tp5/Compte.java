package tp.tp5;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class Compte extends UnicastRemoteObject implements CompteDistant {
    private static final long serialVersionUID = 1L;
    private double solde;

    public Compte(double soldeInitial) throws RemoteException {
        this(soldeInitial, 1100);
    }

    public Compte(double soldeInitial, int portService) throws RemoteException {
        super(portService);
        if (!Double.isFinite(soldeInitial) || soldeInitial < 0) {
            UnicastRemoteObject.unexportObject(this, true);
            throw new IllegalArgumentException("Solde initial invalide.");
        }
        solde = soldeInitial;
    }

    @Override
    public synchronized void debiter(double montant) throws RemoteException {
        verifierMontant(montant);
        if (montant > solde) {
            throw new IllegalArgumentException("Solde insuffisant.");
        }
        solde = solde - montant;
    }

    @Override
    public synchronized void crediter(double montant) throws RemoteException {
        verifierMontant(montant);
        if (!Double.isFinite(solde + montant)) {
            throw new IllegalArgumentException("Le montant est trop grand.");
        }
        solde = solde + montant;
    }

    @Override
    public synchronized double lire_solde() throws RemoteException {
        return solde;
    }

    private void verifierMontant(double montant) {
        if (!Double.isFinite(montant) || montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif et fini.");
        }
    }
}
