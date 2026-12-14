import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MOM extends UnicastRemoteObject implements InterfaceMOM {

    private Map<String, List<String>> topicos = new HashMap<>();
    private Map<String, List<InterfaceMediador>> assinantes = new HashMap<>();

    public MOM() throws RemoteException {
        super();
    }

    public synchronized void publicar(String topico, String mensagem) throws RemoteException {
        // Passo 7: guarda a mensagem no tópico
        if (!topicos.containsKey(topico)) {
            topicos.put(topico, new ArrayList<>());
        }
        topicos.get(topico).add(mensagem);
        System.out.println("[" + topico + "] (" + topicos.get(topico).size() + " guardadas) " + mensagem);

        // Passo 8: avisa todos os assinantes do tópico
        List<InterfaceMediador> lista = assinantes.get(topico);
        if (lista == null) {
            return;
        }
        for (InterfaceMediador mediador : new ArrayList<>(lista)) {
            try {
                mediador.notificar(mensagem);
            } catch (RemoteException e) {
                lista.remove(mediador);
                System.out.println("Assinante desconectado, removido");
            }
        }
    }

    public synchronized void assinar(String topico, InterfaceMediador mediador) throws RemoteException {
        // Passo 9: guarda o mediador como assinante do tópico
        if (!assinantes.containsKey(topico)) {
            assinantes.put(topico, new ArrayList<>());
        }
        assinantes.get(topico).add(mediador);
        System.out.println("Novo assinante no tópico " + topico);

        // entrega o que já estava guardado no tópico
        if (topicos.containsKey(topico)) {
            for (String mensagem : topicos.get(topico)) {
                mediador.notificar(mensagem);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // Passo 6: registra o MOM no RMI com o nome "MOM"
        Registry registry = LocateRegistry.createRegistry(1099);
        registry.rebind("MOM", new MOM());
        System.out.println("MOM rodando na porta 1099");
    }
}
