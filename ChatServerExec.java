package MedinaMatthew_ChatRoomLab;

public class ChatServerExec implements ChatServerExecInterface {

    private static int CHAT_ROOM_PORT;

    public ChatServerExec(int port) {
        CHAT_ROOM_PORT = port;
    }

    @Override
    public void startServer(int port) {
        CHAT_ROOM_PORT = port;

        ChatServer server = new ChatServer(CHAT_ROOM_PORT);
        Thread t = new Thread(server);
        t.start();

        System.out.println("Server thread started on port: " + port);
    }
}
