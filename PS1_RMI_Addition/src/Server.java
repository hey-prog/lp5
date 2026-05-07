import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = 1099;
        String name = "AddService";

        Registry registry = LocateRegistry.createRegistry(port);
        registry.rebind(name, new AddServiceImpl());

        System.out.println("RMI Server started.");
        System.out.println("Service name: " + name);
        System.out.println("Registry port: " + port);
        System.out.println("Keep this terminal running.");
    }
}

