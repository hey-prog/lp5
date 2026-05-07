import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Root {
    // “MPI-style” idea: root distributes chunks to workers, workers compute partial sum, root gathers.
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java Root <PORT> <numWorkers>");
            System.out.println("Example: java Root 5000 3");
            return;
        }

        int port = Integer.parseInt(args[0]);
        int numWorkers = Integer.parseInt(args[1]);

        int[] array = {5, 1, 9, 2, 7, 3, 4, 8, 6, 10, 11, 12}; // sample input

        System.out.println("Root started on port " + port + ", waiting for " + numWorkers + " workers...");

        List<Socket> workers = new ArrayList<>();
        try (ServerSocket server = new ServerSocket(port)) {
            while (workers.size() < numWorkers) {
                Socket s = server.accept();
                workers.add(s);
                System.out.println("Worker connected: " + s.getRemoteSocketAddress());
            }

            int chunkSize = (int) Math.ceil(array.length / (double) numWorkers);
            for (int i = 0; i < numWorkers; i++) {
                int start = i * chunkSize;
                int end = Math.min(array.length, start + chunkSize);

                DataOutputStream out = new DataOutputStream(workers.get(i).getOutputStream());
                out.writeInt(end - start); // length
                for (int j = start; j < end; j++) out.writeInt(array[j]);
                out.flush();
                System.out.println("Sent " + (end - start) + " elements to worker#" + (i + 1));
            }

            int total = 0;
            for (int i = 0; i < numWorkers; i++) {
                DataInputStream in = new DataInputStream(workers.get(i).getInputStream());
                int partial = in.readInt();
                System.out.println("Received partial sum from worker#" + (i + 1) + " = " + partial);
                total += partial;
            }

            System.out.println("FINAL SUM = " + total);
        } finally {
            for (Socket s : workers) {
                try { s.close(); } catch (Exception ignored) {}
            }
        }
    }
}

