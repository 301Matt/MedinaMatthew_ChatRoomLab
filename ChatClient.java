package MedinaMatthew_ChatRoomLab;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javax.swing.JOptionPane;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class ChatClient implements Runnable, ChatClientInterface {

    private static int CHAT_ROOM_PORT = 0;

    private BufferedReader in;
    private PrintWriter out;

    private Stage stage;
    private BorderPane frame = new BorderPane();
    private TextField textField = new TextField();
    private TextArea messageArea = new TextArea();
    private String myScreenName = "";

    ChatClient(int port) {
        CHAT_ROOM_PORT = port;

        // GUI MUST be created on JavaFX Application Thread
        Platform.runLater(() -> {
            stage = new Stage();
            stage.setScene(new Scene(frame, 500, 200));
            stage.setX(ChatClientExec.getClientX());
            stage.setY(ChatClientExec.getClientY());
            stage.setTitle("Chat Client");

            textField.setEditable(false);
            messageArea.setEditable(false);

            frame.setTop(textField);
            frame.setCenter(messageArea);

            stage.show();

            // send message when pressing Enter
            textField.setOnAction(event -> {
                out.println(textField.getText());
                textField.setText("");
            });
        });
    }

    // REQUIRED — the server calls this to get your name
    @Override
    public String getName() {
        return JOptionPane.showInputDialog(
                null,
                "Choose a screen name:",
                "Screen Name Selection",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    @Override
    public void run() {
        try {
            // Task 3: create client socket
            Socket socket = new Socket("localhost", CHAT_ROOM_PORT);
            System.out.println("Client connected to server.");

            // Task 3: setup streams
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            while (true) {
                String line = in.readLine();
                if (line == null) break;

                if (line.startsWith("SUBMITNAME")) {
                    myScreenName = getName();
                    out.println(myScreenName);

                } else if (line.startsWith("NAMEACCEPTED")) {
                    Platform.runLater(() -> textField.setEditable(true));

                } else if (line.startsWith("WRONGNAME")) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Screen name already in use. Try again."
                    );

                } else if (line.startsWith("MESSAGE")) {
                    String msg = line.substring(8);
                    Platform.runLater(() -> messageArea.appendText(msg + "\n"));
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Provided – not used heavily
    public int getServerPort() {
        return CHAT_ROOM_PORT;
    }
}
