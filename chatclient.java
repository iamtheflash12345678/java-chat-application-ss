import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

class ChatClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new ChatClient().start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void start() throws IOException {
        socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // Sync with server prompts
        String serverMsg = in.readLine();
        if (serverMsg != null && serverMsg.contains("username")) {
            String username = JOptionPane.showInputDialog("Enter your username:");
            if (username == null || username.isEmpty()) username = "User";
            out.println(username);
        }

        serverMsg = in.readLine();
        if (serverMsg != null && serverMsg.contains("room code")) {
            String room = JOptionPane.showInputDialog("Enter room code (create new or join existing):");
            if (room == null || room.isEmpty()) room = "default";
            out.println(room);
        }

        // Setup UI
        setupUI();

        // Start listening for messages
        new Thread(this::listenForMessages).start();
    }

    private void setupUI() {
        frame = new JFrame("Java Chat Client");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 500);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);

        inputField = new JTextField();
        sendButton = new JButton("Send");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        frame.setVisible(true);
    }

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (!msg.isEmpty()) {
            out.println(msg);
            inputField.setText("");
            if (msg.equalsIgnoreCase("/exit")) {
                closeConnection();
            }
        }
    }

    private void listenForMessages() {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                chatArea.append(msg + "\n");
            }
        } catch (IOException e) {
            chatArea.append("[Disconnected]\n");
        }
    }

    private void closeConnection() {
        try {
            socket.close();
            frame.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
