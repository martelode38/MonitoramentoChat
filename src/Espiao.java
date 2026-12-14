import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.text.DefaultCaret;

public class Espiao extends JFrame {

    private JTextArea areaMensagens = new JTextArea();
    private JTextField campoPalavras = new JTextField("bomba, ataque, senha");
    private List<PrintWriter> usuarios = new ArrayList<>();
    private InterfaceMOM mom;

    public Espiao(String hostMOM) throws Exception {
        super("Espião");
        // procura o MOM no registro do RMI
        mom = (InterfaceMOM) LocateRegistry.getRegistry(hostMOM, 1099).lookup("MOM");

        JLabel titulo = new JLabel("Espião - monitorando o chat");
        titulo.setOpaque(true);
        titulo.setBackground(new Color(230, 74, 25));
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel rotulo = new JLabel("Palavras suspeitas (separadas por vírgula):");
        rotulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        campoPalavras.setFont(new Font("SansSerif", Font.PLAIN, 15));
        JPanel painelPalavras = new JPanel(new BorderLayout(0, 6));
        painelPalavras.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelPalavras.add(rotulo, BorderLayout.NORTH);
        painelPalavras.add(campoPalavras, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(painelPalavras, BorderLayout.CENTER);

        areaMensagens.setEditable(false);
        ((DefaultCaret) areaMensagens.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        areaMensagens.setLineWrap(true);
        areaMensagens.setWrapStyleWord(true);
        areaMensagens.setFont(new Font("SansSerif", Font.PLAIN, 15));
        areaMensagens.setMargin(new Insets(10, 12, 10, 12));
        areaMensagens.setBackground(new Color(245, 247, 250));

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(areaMensagens), BorderLayout.CENTER);
        setSize(520, 480);
        setLocation(460, 60);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void aguardarUsuarios() throws IOException {
        // Passo 2: espera os usuários e cria uma thread para cada um
        ServerSocket servidor = new ServerSocket(5555);
        areaMensagens.append("Aguardando usuários na porta 5555\n");
        while (true) {
            Socket socket = servidor.accept();
            new Thread(() -> atenderUsuario(socket)).start();
        }
    }

    private void atenderUsuario(Socket socket) {
        PrintWriter saida = null;
        try {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            saida = new PrintWriter(socket.getOutputStream(), true);
            synchronized (usuarios) {
                usuarios.add(saida);
            }

            String mensagem;
            // recebe a mensagem do usuário
            while ((mensagem = entrada.readLine()) != null) {
                areaMensagens.append(mensagem + "\n");
                repassar(mensagem);
                verificar(mensagem);
            }
        } catch (IOException e) {
            areaMensagens.append("Usuário desconectado\n");
        } finally {
            synchronized (usuarios) {
                usuarios.remove(saida);
            }
        }
    }

    private void repassar(String mensagem) {
        // Passo 3: repassa a mensagem para todos os usuários
        synchronized (usuarios) {
            for (PrintWriter usuario : usuarios) {
                usuario.println(mensagem);
            }
        }
    }

    private void verificar(String mensagem) {
        // Passo 4: procura as palavras suspeitas na mensagem
        for (String palavra : campoPalavras.getText().split(",")) {
            palavra = palavra.trim().toLowerCase();
            if (!palavra.isEmpty() && mensagem.toLowerCase().contains(palavra)) {
                try {
                    // Passo 5: publica no MOM via RMI
                    mom.publicar("suspeitas", "Palavra \"" + palavra + "\" em -> " + mensagem);
                    areaMensagens.append("   enviada ao MOM (palavra: " + palavra + ")\n");
                } catch (RemoteException e) {
                    areaMensagens.append("   erro ao enviar ao MOM\n");
                }
                return;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String hostMOM = args.length > 0 ? args[0] : "localhost";
        new Espiao(hostMOM).aguardarUsuarios();
    }
}
