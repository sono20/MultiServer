import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;


public class multiClient {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 10300;
    private static final int CLIENT_COUNT = 50;

    public static void main(String[] args) {
        ExecutorService clientPool = Executors.newFixedThreadPool(CLIENT_COUNT);

        for (int i = 0; i < CLIENT_COUNT; i++) {
            int id = i + 1;
            clientPool.submit(() -> runClient(id));
        }

        clientPool.shutdown();
    }

    private static void runClient(int id) {
        try (
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
        ) {
            System.out.println("Client " + id + " connected.");

            for (int i = 1; i <= 5; i++) {
                String msg = "Hello from client " + id + " [msg " + i + "]";
                out.println(msg);
                String response = in.readLine();
                System.out.printf("Client %d got: %s%n", id, response);
                Thread.sleep(300);
            }

            System.out.println("Client " + id + " done.");

        } catch (IOException | InterruptedException e) {
            System.err.println("Client " + id + " error: " + e.getMessage());
        }
    }
}
