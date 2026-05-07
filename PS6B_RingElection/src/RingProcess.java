import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

public class RingProcess {
    private final int id;
    private final int listenPort;
    private final String nextHost;
    private final int nextPort;
    private volatile int coordinator = -1;

    public RingProcess(int id, int listenPort, String nextHost, int nextPort) {
        this.id = id;
        this.listenPort = listenPort;
        this.nextHost = nextHost;
        this.nextPort = nextPort;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 5) {
            System.out.println("Usage: java RingProcess <id> <listenPort> <nextHost> <nextPort> <startElection(true/false)>");
            System.out.println("Example: java RingProcess 2 9102 192.168.1.20 9103 false");
            return;
        }

        int id = Integer.parseInt(args[0]);
        int listenPort = Integer.parseInt(args[1]);
        String nextHost = args[2];
        int nextPort = Integer.parseInt(args[3]);
        boolean startElection = Boolean.parseBoolean(args[4]);

        RingProcess p = new RingProcess(id, listenPort, nextHost, nextPort);
        p.startServer();

        System.out.println("P" + id + " listening on " + listenPort + " -> next " + nextHost + ":" + nextPort);
        if (startElection) {
            Thread.sleep(800);
            p.sendToNext("ELECTION|" + id + "|" + id); // initiator|idList
            System.out.println("P" + id + " -> ELECTION started");
        }
    }

    private void startServer() throws Exception {
        ServerSocket server = new ServerSocket(listenPort);
        Thread t = new Thread(() -> {
            try (ServerSocket ss = server) {
                while (true) {
                    Socket s = ss.accept();
                    new Thread(() -> handle(s)).start();
                }
            } catch (Exception ignored) {}
        });
        t.setDaemon(false);
        t.start();
    }

    private void handle(Socket socket) {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

            String msg = in.readLine();
            if (msg == null) return;

            if (msg.startsWith("ELECTION|")) {
                // ELECTION|initiator|id1,id2,id3
                String[] parts = msg.split("\\|", 3);
                int initiator = Integer.parseInt(parts[1]);
                String list = parts[2];

                Set<Integer> seen = parseIds(list);
                if (!seen.contains(id)) list = list + "," + id;

                System.out.println("P" + id + " <- ELECTION (init=P" + initiator + ") list=" + list);

                if (initiator == id) {
                    int max = seen.stream().mapToInt(x -> x).max().orElse(id);
                    if (id > max) max = id;
                    coordinator = max;
                    System.out.println("P" + id + " computed COORDINATOR = P" + max);
                    sendToNext("COORDINATOR|" + max);
                } else {
                    sendToNext("ELECTION|" + initiator + "|" + list);
                }
                out.println("OK");
                return;
            }

            if (msg.startsWith("COORDINATOR|")) {
                int coord = Integer.parseInt(msg.split("\\|", 2)[1]);
                coordinator = coord;
                System.out.println("P" + id + " <- COORDINATOR is P" + coord);
                if (coord != id) sendToNext(msg); // forward until comes back
                out.println("ACK");
                return;
            }

            out.println("UNKNOWN");
        } catch (Exception ignored) {}
    }

    private void sendToNext(String msg) throws Exception {
        try (Socket s = new Socket(nextHost, nextPort);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            System.out.println("P" + id + " -> " + msg + " to next");
            out.println(msg);
        }
    }

    private static Set<Integer> parseIds(String csv) {
        Set<Integer> set = new HashSet<>();
        for (String p : csv.split(",")) {
            String t = p.trim();
            if (!t.isEmpty()) set.add(Integer.parseInt(t));
        }
        return set;
    }
}

