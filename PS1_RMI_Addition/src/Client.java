import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Client {
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Usage: java Client <SERVER_IP> <a> <b>");
            return;
        }

        String host = args[0];
        int a = Integer.parseInt(args[1]);
        int b = Integer.parseInt(args[2]);

        Registry registry = LocateRegistry.getRegistry(host, 1099);
        AddService svc = (AddService) registry.lookup("AddService");

        int sum = svc.add(a, b);
        System.out.println("Result from server = " + sum);
    }
}

