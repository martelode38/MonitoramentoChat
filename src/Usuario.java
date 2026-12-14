import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.*;
import javax.swing.text.DefaultCaret;

public class Usuario extends JFrame {

    private JTextArea areaChat = new JTextArea();
    private JTextField campoMensagem = new JTextField();
    private PrintWriter saida;
    private String nome;

    public Usuario(String nome, String hostEspiao) throws IOException {
        super("Chat - " + nome);
        this.nome = nome;

        // conecta no espião pelo socket
        Socket socket = new Socket(hostEspiao, 5555);
        saida = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        JLabel titulo = new JLabel("Chat - " + nome);
        titulo.setOpaque(true);
        titulo.setBackground(new Color(68, 114, 196));
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        areaChat.setEditable(false);
        ((DefaultCaret) areaChat.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        areaChat.setFont(new Font("SansSerif", Font.PLAIN, 15));
        areaChat.setMargin(new Insets(10, 12, 10, 12));
        areaChat.setBackground(new Color(245, 247, 250));

        campoMensagem.setFont(new Font("SansSerif", Font.PLAIN, 15));
        JButton botaoEnviar = new JButton("Enviar");
        botaoEnviar.addActionListener(e -> enviar());
        campoMensagem.addActionListener(e -> enviar());

        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(campoMensagem, BorderLayout.CENTER);
        painel.add(botaoEnviar, BorderLayout.EAST);

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(areaChat), BorderLayout.CENTER);
        add(painel, BorderLayout.SOUTH);
        setSize(420, 450);
        setLocationByPlatform(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        new Thread(() -> receber(entrada)).start();
    }

    private void enviar() {
        String texto = campoMensagem.getText().trim();
        if (texto.isEmpty()) {
            return;
        }
        // Passo 1: envia a mensagem para o espião pelo socket
        saida.println(nome + ": " + texto);
        campoMensagem.setText("");
    }

    private void receber(BufferedReader entrada) {
        try {
            String mensagem;
            // recebe a mensagem do espião e mostra na tela
            while ((mensagem = entrada.readLine()) != null) {
                areaChat.append(mensagem + "\n");
            }
        } catch (IOException e) {
            areaChat.append("Conexão encerrada\n");
        }
    }

    public static void main(String[] args) throws IOException {
        String nome = args.length > 0 ? args[0] : JOptionPane.showInputDialog("Seu nome:");
        String hostEspiao = args.length > 1 ? args[1] : "localhost";
        new Usuario(nome, hostEspiao);
    }
}
