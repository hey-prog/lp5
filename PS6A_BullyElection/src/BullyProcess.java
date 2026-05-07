import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BullyProcess {
    private static class Peer {
        final int id;
        final String host;
        final int port;
        Peer(int id, String host, int port) { this.id = id; this.host = host; this.port = port; }
    }

    private final int myId;
    private final int myPort;
    private final List<Peer> peers;
    private volatile boolean electionInProgress = false;
    private volatile int coordinatorId = -1;

    public BullyProcess(int myId, int myPort, List<Peer> peers) {
        this.myId = myId;
        this.myPort = myPort;
        this.peers = peers;
        this.peers.sort(Comparator.comparingInt(p -> p.id));
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Usage: java BullyProcess <myId> <myPort> <peerList> [startElection(true/false)]");
            System.out.println("peerList format: id@host:port,id@host:port");
            System.out.println("Example: java BullyProcess 1 9001 \"2@192.168.1.10:9002,3@192.168.1.20:9003\" true");
            return;
        }

        int myId = Integer.parseInt(args[0]);
        int myPort = Integer.parseInt(args[1]);
        List<Peer> peers = parsePeers(args[2]);
        boolean startElection = (args.length >= 4) && Boolean.parseBoolean(args[3]);

        BullyProcess p = new BullyProcess(myId, myPort, peers);
        p.startServer();

        System.out.println("P" + myId + " started on port " + myPort);
        if (startElection) {
            Thread.sleep(500);
            p.startElection("manual");
        }
    }

    private void startServer() throws Exception {
        ServerSocket server = new ServerSocket(myPort);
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
                int from = Integer.parseInt(msg.split("\\|", 2)[1]);
                System.out.println("P" + myId + " <- ELECTION from P" + from);
                out.println("OK|" + myId);
                if (!electionInProgress) startElection("received from P" + from);
                return;
            }

            if (msg.startsWith("COORDINATOR|")) {
                int coord = Integer.parseInt(msg.split("\\|", 2)[1]);
                coordinatorId = coord;
                electionInProgress = false;
                System.out.println("P" + myId + " <- COORDINATOR is P" + coord);
                out.println("ACK");
                return;
            }

            out.println("UNKNOWN");
        } catch (Exception ignored) {}
    }

    private void startElection(String reason) {
        electionInProgress = true;
        System.out.println("P" + myId + " starts election (" + reason + ")");

        boolean gotOk = false;
        for (Peer peer : higherPeers()) {
            try {
                String resp = send(peer, "ELECTION|" + myId, 400);
                if (resp != null && resp.startsWith("OK|")) {
                    System.out.println("P" + myId + " <- OK from P" + peer.id);
                    gotOk = true;
                }
            } catch (Exception ignored) {}
        }

        if (!gotOk) {
            coordinatorId = myId;
            electionInProgress = false;
            System.out.println("P" + myId + " becomes COORDINATOR");
            for (Peer peer : lowerPeers()) {
                try {
                    send(peer, "COORDINATOR|" + myId, 400);
                    System.out.println("P" + myId + " -> COORDINATOR to P" + peer.id);
                } catch (Exception ignored) {}
            }
        } else {
            System.out.println("P" + myId + " waits for COORDINATOR message...");
        }
    }

    private String send(Peer peer, String msg, int timeoutMs) throws Exception {
        try (Socket s = new Socket(peer.host, peer.port)) {
            s.setSoTimeout(timeoutMs);
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            System.out.println("P" + myId + " -> " + msg + " to P" + peer.id);
            out.println(msg);
            return in.readLine();
        }
    }

    private List<Peer> higherPeers() {
        List<Peer> list = new ArrayList<>();
        for (Peer p : peers) if (p.id > myId) list.add(p);
        return list;
    }

    private List<Peer> lowerPeers() {
        List<Peer> list = new ArrayList<>();
        for (Peer p : peers) if (p.id < myId) list.add(p);
        return list;
    }

    private static List<Peer> parsePeers(String peerList) {
        List<Peer> peers = new ArrayList<>();
        if (peerList.trim().isEmpty()) return peers;
        String[] items = peerList.split(",");
        for (String it : items) {
            // id@host:port
            String[] a = it.trim().split("@");
            int id = Integer.parseInt(a[0]);
            String[] hp = a[1].split(":");
            peers.add(new Peer(id, hp[0], Integer.parseInt(hp[1])));
        }
        return peers;
    }
}

