import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TokenProcess {
    public static void main(String[] args) throws Exception {
        if (args.length < 5) {
            System.out.println("Usage: java TokenProcess <id> <listenPort> <nextHost> <nextPort> <startToken(true/false)>");
            System.out.println("Example: java TokenProcess 1 8001 192.168.1.10 8002 true");
            return;
        }

        int id = Integer.parseInt(args[0]);
        int listenPort = Integer.parseInt(args[1]);
        String nextHost = args[2];
        int nextPort = Integer.parseInt(args[3]);
        boolean startToken = Boolean.parseBoolean(args[4]);

        try (ServerSocket server = new ServerSocket(listenPort)) {
            System.out.println("P" + id + " listening on " + listenPort + " -> next " + nextHost + ":" + nextPort);

            if (startToken) {
                // Give others time to start
                Thread.sleep(1000);
                sendToken(nextHost, nextPort, "TOKEN");
                System.out.println("P" + id + " generated initial TOKEN");
            }

            while (true) {
                Socket s = server.accept();
                new Thread(() -> handleToken(id, s, nextHost, nextPort)).start();
            }
        }
    }

    private static void handleToken(int id, Socket socket, String nextHost, int nextPort) {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            String msg = in.readLine();
            if (!"TOKEN".equalsIgnoreCase(msg)) return;

            // Critical Section
            System.out.println("P" + id + " ENTER CS");
            Thread.sleep(500);
            System.out.println("P" + id + " EXIT  CS");

            sendToken(nextHost, nextPort, "TOKEN");
        } catch (Exception ignored) {
        }
    }

    private static void sendToken(String host, int port, String token) throws Exception {
        try (Socket s = new Socket(host, port);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            out.println(token);
        }
    }
}

