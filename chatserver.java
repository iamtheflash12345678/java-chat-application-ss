import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final int PORT = 12345;
    private static Map<String, List<ClientHandler>> lobbies = new HashMap<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            new Thread(new ClientHandler(socket)).start();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String username;
        private String roomCode;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Enter your username:");
                username = in.readLine();
                if (username == null) { socket.close(); return; }

                out.println("Enter room code (create new or join existing):");
                roomCode = in.readLine();
                if (roomCode == null) { socket.close(); return; }

                synchronized (lobbies) {
                    lobbies.putIfAbsent(roomCode, new ArrayList<>());
                    lobbies.get(roomCode).add(this);
                }

                broadcast(roomCode, "[Server] " + username + " joined the room.");

                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.equalsIgnoreCase("/exit")) break;
                    broadcast(roomCode, username + ": " + msg);
                }

                synchronized (lobbies) {
                    List<ClientHandler> list = lobbies.get(roomCode);
                    if (list != null) list.remove(this);
                }
                broadcast(roomCode, "[Server] " + username + " left the room.");
                socket.close();

            } catch (IOException e) {
                // handle abrupt disconnect
                synchronized (lobbies) {
                    List<ClientHandler> list = lobbies.get(roomCode);
                    if (list != null) list.remove(this);
                }
            }
        }

        private void broadcast(String roomCode, String msg) {
            synchronized (lobbies) {
                List<ClientHandler> list = lobbies.get(roomCode);
                if (list == null) return;
                for (ClientHandler client : new ArrayList<>(list)) {
                    client.out.println(msg);
                }
            }
        }
    }
}
