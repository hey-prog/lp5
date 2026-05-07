import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CalculatorClient {
    public static void main(String[] args) throws Exception {
        if (args.length < 5) {
            System.out.println("Usage: java CalculatorClient <SERVER_IP> <PORT> <op(add|sub|mul|div)> <a> <b>");
            System.out.println("Example: java CalculatorClient 192.168.1.10 8080 add 10 20");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        String op = args[2];
        String a = args[3];
        String b = args[4];

        String url = "http://" + host + ":" + port + "/" + op + "?a=" + a + "&b=" + b;
        System.out.println("Request: " + url);

        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");

        int code = con.getResponseCode();
        BufferedReader in = new BufferedReader(new InputStreamReader(
                (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream()
        ));

        String line;
        while ((line = in.readLine()) != null) {
            System.out.println(line);
        }
        in.close();
    }
}

