import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static List<Socket> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(2000);
        while (true) {
            Socket client = server.accept();
            clients.add(client);
            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equalsIgnoreCase("quit")) break;
                broadcast(line, client);
                System.out.println("Received: " + line);
            }
            client.close();
            clients.remove(client);
        } catch (IOException e) {
        }
    }

    private static void broadcast(String message, Socket sender) {
        for (Socket client : clients) {
            if (client != sender) {
                try {
                    PrintWriter writer = new PrintWriter(client.getOutputStream(), true);
                    writer.println(message);
                } catch (IOException e) {
                }
            }
        }
    }
}