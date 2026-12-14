import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceMediador extends Remote {

    void notificar(String mensagem) throws RemoteException;
}
