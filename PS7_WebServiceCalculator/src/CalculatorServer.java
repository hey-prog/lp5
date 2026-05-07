import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class CalculatorServer {
    public static void main(String[] args) throws Exception {
        int port = (args.length >= 1) ? Integer.parseInt(args[0]) : 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/add", ex -> handle(ex, "add"));
        server.createContext("/sub", ex -> handle(ex, "sub"));
        server.createContext("/mul", ex -> handle(ex, "mul"));
        server.createContext("/div", ex -> handle(ex, "div"));
        server.setExecutor(null);

        server.start();
        System.out.println("Calculator Web Service started on port " + port);
        System.out.println("Examples:");
        System.out.println("  /add?a=10&b=20");
        System.out.println("  /div?a=10&b=2");
    }

    private static void handle(HttpExchange ex, String op) throws IOException {
        try {
            Map<String, String> q = queryParams(ex.getRequestURI());
            double a = Double.parseDouble(q.getOrDefault("a", "0"));
            double b = Double.parseDouble(q.getOrDefault("b", "0"));

            double res;
            switch (op) {
                case "add": res = a + b; break;
                case "sub": res = a - b; break;
                case "mul": res = a * b; break;
                case "div":
                    if (b == 0) throw new IllegalArgumentException("Division by zero");
                    res = a / b;
                    break;
                default: throw new IllegalArgumentException("Unknown operation");
            }

            write(ex, 200, "RESULT=" + res + "\n");
        } catch (Exception e) {
            write(ex, 400, "ERROR=" + e.getMessage() + "\n");
        }
    }

    private static void write(HttpExchange ex, int code, String body) throws IOException {
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        byte[] bytes = body.getBytes();
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> queryParams(URI uri) {
        Map<String, String> map = new HashMap<>();
        String q = uri.getRawQuery();
        if (q == null || q.isEmpty()) return map;
        for (String part : q.split("&")) {
            String[] kv = part.split("=", 2);
            String k = kv[0];
            String v = (kv.length == 2) ? kv[1] : "";
            map.put(k, v);
        }
        return map;
    }
}

