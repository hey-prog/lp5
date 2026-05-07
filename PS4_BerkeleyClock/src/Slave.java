import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Slave {
    private static long offsetMs = 0; // simulated clock drift adjustment

    public static void main(String[] args) throws Exception {
        int port = (args.length >= 1) ? Integer.parseInt(args[0]) : 7000;

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Slave started on port " + port);
            while (true) {
                Socket s = server.accept();
                new Thread(() -> handle(s)).start();
            }
        }
    }

    private static void handle(Socket socket) {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

            String line = in.readLine();
            if (line == null) return;

            if (line.equalsIgnoreCase("TIME")) {
                long t = System.currentTimeMillis() + offsetMs;
                out.println(t);
                return;
            }

            if (line.startsWith("ADJUST|")) {
                long delta = Long.parseLong(line.split("\\|", 2)[1]);
                offsetMs += delta;
                out.println("OK");
                System.out.println("Adjusted by " + delta + " ms. New offset=" + offsetMs + " ms");
                return;
            }

            out.println("ERROR");
        } catch (Exception ignored) {
        }
    }
}

