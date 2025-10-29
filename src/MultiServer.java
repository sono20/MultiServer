import java.io.*;
import java.net.*;

public class MultiServer {

    private static final int PORT = 10300;

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            server.setReuseAddress(true);
            System.out.println("Server is running on IP " + InetAddress.getLocalHost().getHostAddress() + "\n"
                    + "On port: " + PORT);
            while (true) {
                Socket client = server.accept();
                System.out.println("Accepted connection from " + client.getInetAddress().getHostAddress());
                new Thread(new ClientHandler(client)).start();
            }

        } catch (IOException err) {
            err.printStackTrace();
        }
    }
    private static class ClientHandler implements Runnable {
        private final Socket clientSocket;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println(clientSocket.getRemoteSocketAddress() + ": " + line);
                    out.println("Echo: " + line);
                }
            } catch (IOException err) {
                System.err.println("Client error: " + err.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException err) {
                    err.printStackTrace();
                }
            }
        }
    }
}