import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.*;
import java.net.*;

public class Client extends Application {
    Socket socket;
    PrintWriter writer;
    BufferedReader reader;
    TextArea chat = new TextArea();

    public static void main(String[] args) {
        launch(args);
    }

    public void start(Stage stage) {
        TextField input = new TextField();
        Button send = new Button("Send");
        HBox inputArea = new HBox(input, send);
        VBox root = new VBox(chat, inputArea);
        chat.setEditable(false);

        send.setOnAction(e -> {
            String text = input.getText();
            writer.println(text);
            input.clear();
            if (text.equalsIgnoreCase("quit")) {
                try {
                    socket.close();
                    stage.close();
                } catch (IOException ex) {
                }
            }
        });

        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("Client");
        stage.show();

        try {
            socket = new Socket("localhost", 2000);
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            new Thread(this::readMessages).start();
        } catch (IOException e) {
        }
    }

    private void readMessages() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                String msg = line;
                javafx.application.Platform.runLater(() -> chat.appendText(msg + "\n"));
            }
        } catch (IOException e) {
        }
    }
}