import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class Worker {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java Worker <ROOT_IP> <ROOT_PORT>");
            System.out.println("Example: java Worker 192.168.1.10 5000");
            return;
        }

        String rootIp = args[0];
        int rootPort = Integer.parseInt(args[1]);

        try (Socket socket = new Socket(rootIp, rootPort)) {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            int n = in.readInt();
            int sum = 0;
            for (int i = 0; i < n; i++) sum += in.readInt();

            System.out.println("Worker computed partial sum = " + sum);
            out.writeInt(sum);
            out.flush();
        }
    }
}

