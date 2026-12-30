package software.ulpgc.kata3.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class LocalBookServer implements AutoCloseable {

    private final HttpServer server;

    public LocalBookServer() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        registerRoutes();
        this.server.start();
    }

    public String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    private void registerRoutes() {
        server.createContext("/books", exchange -> sendJson(exchange, 200, """
                [
                    {"id": 1, "title": "The Island", "year": 2020},
                    {"id": 2, "title": "Clean Code", "year": 2008},
                    {"id": 3, "title": "Effective Java", "year": 2018}
                ]
                """));

        server.createContext("/books-error", exchange ->
                sendJson(exchange, 500, "{\"error\": \"Internal server error\"}"));

        server.createContext("/books-invalid-json", exchange ->
                sendJson(exchange, 200, "{ invalid json ["));

        server.createContext("/books-slow", exchange -> {
            try {
                Thread.sleep(2500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }

            sendJson(exchange, 200, "[]");
        });
    }

    private void sendJson(
            com.sun.net.httpserver.HttpExchange exchange,
            int status,
            String body
    ) throws IOException {

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}