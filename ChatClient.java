import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClient extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField usernameField;
    private JButton connectButton;
    private JButton sendButton;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String serverAddress = "localhost";
    private int serverPort = 1234;

    public ChatClient() {
        setTitle("Chat Client");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        
        JPanel panel = new JPanel(new BorderLayout());
        
        // Connection panel
        JPanel connectionPanel = new JPanel(new FlowLayout());
        usernameField = new JTextField(10);
        connectButton = new JButton("Connect");
        connectionPanel.add(new JLabel("Username:"));
        connectionPanel.add(usernameField);
        connectionPanel.add(connectButton);
        
        // Message panel
        JPanel messagePanel = new JPanel(new BorderLayout());
        messageField = new JTextField();
        sendButton = new JButton("Send");
        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(sendButton, BorderLayout.EAST);
        
        connectButton.addActionListener(e -> connectToServer());
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());
        
        panel.add(connectionPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(messagePanel, BorderLayout.SOUTH);
        
        add(panel);
        
        connectButton.setEnabled(true);
        sendButton.setEnabled(false);
        messageField.setEnabled(false);
    }

    private void connectToServer() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            appendToChat("Please enter a username");
            return;
        }
        
        new Thread(() -> {
            try {
                socket = new Socket(serverAddress, serverPort);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                // Send username first
                out.println(username);
                
                SwingUtilities.invokeLater(() -> {
                    connectButton.setEnabled(false);
                    usernameField.setEnabled(false);
                    sendButton.setEnabled(true);
                    messageField.setEnabled(true);
                    appendToChat("Connected to server as " + username);
                });
                
                String response;
                while ((response = in.readLine()) != null) {
                    appendToChat(response);
                }
            } catch (ConnectException e) {
                appendToChat("Server not available");
            } catch (IOException e) {
                appendToChat("Connection error: " + e.getMessage());
            } finally {
                disconnect();
            }
        }).start();
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty() || out == null) return;
        
        out.println(message);
        messageField.setText("");
    }

    private void appendToChat(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private void disconnect() {
        try {
            if (socket != null) socket.close();
            if (in != null) in.close();
            if (out != null) out.close();
            
            SwingUtilities.invokeLater(() -> {
                connectButton.setEnabled(true);
                usernameField.setEnabled(true);
                sendButton.setEnabled(false);
                messageField.setEnabled(false);
                appendToChat("Disconnected from server");
            });
        } catch (IOException e) {
            appendToChat("Error disconnecting: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatClient client = new ChatClient();
            client.setVisible(true);
        });
    }
}
