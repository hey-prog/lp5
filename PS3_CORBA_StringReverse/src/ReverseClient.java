import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ReverseClient {
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Usage: java ReverseClient <SERVER_IP> <PORT> <text>");
            System.out.println("Example: java ReverseClient 192.168.1.10 6000 \"hello\"");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        String text = args[2];

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("REVERSE|" + text);
            String resp = in.readLine();
            System.out.println("Server response: " + resp);
        }
    }
}

