import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ReverseServer {
    public static void main(String[] args) throws Exception {
        int port = (args.length >= 1) ? Integer.parseInt(args[0]) : 6000;

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Reverse Server started on port " + port);
            System.out.println("Waiting for clients...");

            while (true) {
                Socket client = server.accept();
                new Thread(() -> handle(client)).start();
            }
        }
    }

    private static void handle(Socket client) {
        try (Socket c = client;
             BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream()));
             PrintWriter out = new PrintWriter(c.getOutputStream(), true)) {

            String input = in.readLine();
            if (input == null) return;

            // Simple “IDL-like” operation name:
            // REVERSE|hello world
            String[] parts = input.split("\\|", 2);
            String op = parts[0];
            String data = (parts.length == 2) ? parts[1] : "";

            if (!"REVERSE".equalsIgnoreCase(op)) {
                out.println("ERROR|Unknown operation");
                return;
            }

            String reversed = new StringBuilder(data).reverse().toString();
            out.println("OK|" + reversed);
            System.out.println("Handled REVERSE for " + c.getRemoteSocketAddress());
        } catch (Exception e) {
            // keep server alive
        }
    }
}

