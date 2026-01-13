import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ClienteChat {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton connectButton, sendButton;
    private JTextField usernameField, serverField, portField;

    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private String username;

    public ClienteChat() {
        ClienteChat();
    }

    private void ClienteChat() {
        frame = new JFrame("Chat");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 500);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(3, 1));

        JPanel serverPanel = new JPanel();
        serverPanel.add(new JLabel("IP:"));
        serverField = new JTextField("localhost", 12);
        serverPanel.add(serverField);

        JPanel portPanel = new JPanel();
        portPanel.add(new JLabel("Port:"));
        portField = new JTextField("", 5);
        portPanel.add(portField);

        JPanel namePanel = new JPanel();
        namePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(10);
        namePanel.add(usernameField);

        connectButton = new JButton("Conectar");
        namePanel.add(connectButton);

        topPanel.add(serverPanel);
        topPanel.add(portPanel);
        topPanel.add(namePanel);

        chatArea = new JTextArea(15, 35);
        chatArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(chatArea);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(new JLabel("Mensagem:"));
        messageField = new JTextField(25);
        messageField.setEnabled(false);
        bottomPanel.add(messageField);

        sendButton = new JButton("Enviar");
        sendButton.setEnabled(false);
        bottomPanel.add(sendButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        setupButtonActions();

        frame.setVisible(true);
    }

    private void setupButtonActions() {
        connectButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                connect();
            }
        });

        sendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        messageField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
    }

    private void connect() {
        username = usernameField.getText().trim();
        String server = serverField.getText().trim();
        String portText = portField.getText().trim();

        if (username.isEmpty() || server.isEmpty() || portText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Preencha tudo");
            return;
        }

        try {
            int port = Integer.parseInt(portText);

            socket = new Socket(server, port);
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.write(username);
            out.newLine();
            out.flush();

            messageField.setEnabled(true);
            sendButton.setEnabled(true);
            usernameField.setEnabled(false);
            serverField.setEnabled(false);
            portField.setEnabled(false);
            connectButton.setEnabled(false);

            chatArea.append(username +" Conectado"+ "\n");

            Thread receiverThread = new Thread(new Runnable() {
                public void run() {
                    receiveMessages();
                }
            });
            receiverThread.start();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Port deve ser um número");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Erro: " + e.getMessage());
        }
    }

    private void receiveMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                final String finalMessage = message;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        chatArea.append(finalMessage + "\n");
                    }
                });
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    chatArea.append("Desconectado\n");
                }
            });
        }
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            try {

                chatArea.append(username+ ": " + message + "\n");

                out.write(username + ": " + message);
                out.newLine();
                out.flush();
                messageField.setText("");
            } catch (IOException e) {
                chatArea.append("Erro ao enviar mensagem\n");
            }
        }
    }

    public static void main(String[] args) {
        new ClienteChat();
    }
}
