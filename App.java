import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class App {

    public static void main(String[] args) throws Exception {

        String portValue = System.getenv("PORT");
        int port = Integer.parseInt(portValue);

        HttpServer server =
                HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", new HomeHandler());
        server.createContext("/employee", new EmployeeHandler());
        server.createContext("/health", new HealthHandler());

        server.setExecutor(null);

        System.out.println(
                "Employee API started on port " + port
        );

        server.start();
    }

    static class HomeHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange)
                throws IOException {

            String company = System.getenv("COMPANY");
            String appName = System.getenv("APP_NAME");
            String environment = System.getenv("ENVIRONMENT");
            String version = System.getenv("VERSION");

            String response = """
            {
              "company": "%s",
              "application": "%s",
              "environment": "%s",
              "version": "%s",
              "status": "Running"
            }
            """.formatted(
                    company,
                    appName,
                    environment,
                    version
            );

            sendResponse(exchange, response);
        }
    }

    static class EmployeeHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange)
                throws IOException {

            String response = """
            {
              "employee_id": 1001,
              "name": "Konda Reddy",
              "role": "DevOps Engineer",
              "department": "SRE",
              "status": "Active"
            }
            """;

            sendResponse(exchange, response);
        }
    }

    static class HealthHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange)
                throws IOException {

            String response = """
            {
              "status": "UP"
            }
            """;

            sendResponse(exchange, response);
        }
    }

    static void sendResponse(
            HttpExchange exchange,
            String response) throws IOException {

        exchange.getResponseHeaders()
                .add("Content-Type", "application/json");

        byte[] responseBytes =
                response.getBytes();

        exchange.sendResponseHeaders(
                200,
                responseBytes.length
        );

        OutputStream outputStream =
                exchange.getResponseBody();

        outputStream.write(responseBytes);
        outputStream.close();
    }
}
