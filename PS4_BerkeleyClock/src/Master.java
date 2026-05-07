import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Master {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java Master <SLAVE_IP> <SLAVE_PORT>");
            System.out.println("Example: java Master 192.168.1.20 7000");
            return;
        }

        String slaveIp = args[0];
        int slavePort = Integer.parseInt(args[1]);

        long masterTime = System.currentTimeMillis();
        long slaveTime = requestSlaveTime(slaveIp, slavePort);

        long diff = slaveTime - masterTime; // positive means slave ahead
        long adjust = -diff; // bring slave to master's time

        System.out.println("Master time (ms): " + masterTime);
        System.out.println("Slave  time (ms): " + slaveTime);
        System.out.println("Difference (slave-master) = " + diff + " ms");
        System.out.println("Sending adjustment to slave: " + adjust + " ms");

        sendAdjust(slaveIp, slavePort, adjust);
        System.out.println("Done.");
    }

    private static long requestSlaveTime(String ip, int port) throws Exception {
        try (Socket s = new Socket(ip, port);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            out.println("TIME");
            return Long.parseLong(in.readLine());
        }
    }

    private static void sendAdjust(String ip, int port, long adjust) throws Exception {
        try (Socket s = new Socket(ip, port);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            out.println("ADJUST|" + adjust);
            in.readLine(); // OK
        }
    }
}

