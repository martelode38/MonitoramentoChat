import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceMOM extends Remote {

    void publicar(String topico, String mensagem) throws RemoteException;

    void assinar(String topico, InterfaceMediador mediador) throws RemoteException;
}
