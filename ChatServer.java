package MedinaMatthew_ChatRoomLab;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;

public class ChatServer implements Runnable {

    private static int CHAT_ROOM_PORT;

    private static HashSet<String> names = new HashSet<String>();
    private static HashSet<PrintWriter> writers = new HashSet<PrintWriter>();

    ChatServer(int port) {
        CHAT_ROOM_PORT = port;
    }

    @Override
    public void run() {
        System.out.println("Chat server starting...");
        
        try (ServerSocket listener = new ServerSocket(CHAT_ROOM_PORT)) {
            System.out.println("The chat server is running on port " + CHAT_ROOM_PORT);

            while (true) {

                // -------------------------
                // Task 2: Accept new client
                // -------------------------
                Socket clientSocket = listener.accept();
                System.out.println("Client connected.");

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        clientSocket.getOutputStream(), true);

                // -------------------------
                // Handle screen-name logic
                // -------------------------
                String name = null;
                while (name == null) {
                    out.println("SUBMITNAME");
                    name = in.readLine();

                    if (name == null || name.trim().equals("") || name.equals("null")) {
                        name = null;
                    } else if (names.contains(name)) {
                        out.println("WRONGNAME");
                        name = null;
                    } else {
                        names.add(name);
                    }
                }

                out.println("NAMEACCEPTED");
                writers.add(out);

                // -------------------------
                // Start per-client thread
                // -------------------------
                ServerThreadForClient svrForClient =
                        new ServerThreadForClient(in, out, name, clientSocket);
                Thread t = new Thread(svrForClient);
                t.start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class ServerThreadForClient implements Runnable {
        BufferedReader in;
        PrintWriter out;
        String name;
        Socket clientSocket;

        ServerThreadForClient(BufferedReader in, PrintWriter out, String name, Socket socket) {
            this.in = in;
            this.out = out;
            this.name = name;
            this.clientSocket = socket;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String input = in.readLine();
                    if (input == null) {
                        break;
                    }

                    for (PrintWriter writer : writers) {
                        writer.println("MESSAGE " + name + ": " + input);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (name != null) names.remove(name);
                if (out != null) writers.remove(out);
                try { clientSocket.close(); } catch (IOException e) {}
            }
        }
    }
}
