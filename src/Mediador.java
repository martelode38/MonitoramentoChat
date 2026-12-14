import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.text.DefaultCaret;

public class Mediador extends JFrame implements InterfaceMediador {

    private JTextArea areaNotificacoes = new JTextArea();
    private JLabel titulo = new JLabel("Mediador - tópico \"suspeitas\"");
    private int total = 0;

    public Mediador(String hostMOM) throws Exception {
        super("Mediador");
        titulo.setOpaque(true);
        titulo.setBackground(new Color(31, 56, 100));
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        areaNotificacoes.setEditable(false);
        ((DefaultCaret) areaNotificacoes.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        areaNotificacoes.setLineWrap(true);
        areaNotificacoes.setWrapStyleWord(true);
        areaNotificacoes.setFont(new Font("SansSerif", Font.PLAIN, 15));
        areaNotificacoes.setMargin(new Insets(10, 12, 10, 12));
        areaNotificacoes.setForeground(new Color(160, 30, 30));
        areaNotificacoes.setBackground(new Color(255, 248, 245));

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(areaNotificacoes), BorderLayout.CENTER);
        setSize(520, 400);
        setLocation(1000, 60);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        // Passo 9: vira objeto remoto e registra interesse no tópico
        InterfaceMediador stub = (InterfaceMediador) UnicastRemoteObject.exportObject(this, 0);
        InterfaceMOM mom = (InterfaceMOM) LocateRegistry.getRegistry(hostMOM, 1099).lookup("MOM");
        mom.assinar("suspeitas", stub);
    }

    public void notificar(String mensagem) {
        // Passo 10: mostra a notificação na tela
        total++;
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        areaNotificacoes.append("[" + hora + "] " + mensagem + "\n\n");
        titulo.setText("Mediador - tópico \"suspeitas\" - notificações: " + total);
    }

    public static void main(String[] args) throws Exception {
        String hostMOM = args.length > 0 ? args[0] : "localhost";
        new Mediador(hostMOM);
    }
}
