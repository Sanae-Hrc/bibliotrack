package ma.etude.bibliotrack;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {
        public static void main(String[] args) throws IOException {
                int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "5000"));
                HttpServer server = createServer(new InetSocketAddress("0.0.0.0", port));
                server.start();
                System.out.println("BiblioTrack API demarree sur le port " + port);
        }

        static HttpServer createServer(InetSocketAddress address) throws IOException {
                HttpServer server = HttpServer.create(address, 0);
                server.createContext("/sante", exchange -> {
                        if (!"GET".equals(exchange.getRequestMethod())) {
                                envoyerJson(exchange, 405, "{\"erreur\":\"Methode non autorisee\"}");
                                return;
                        }
                        envoyerJson(exchange, 200, "{\"statut\":\"ok\"}");
                });

                server.setExecutor(null);
                return server;
        }

        public static void envoyerJson(HttpExchange exchange, int status, String json) throws IOException {
                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.sendResponseHeaders(status, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                }
        }
}