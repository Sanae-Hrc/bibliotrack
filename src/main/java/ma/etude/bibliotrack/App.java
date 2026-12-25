package ma.etude.bibliotrack;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App {
        private static final Logger LOGGER = Logger.getLogger(App.class.getName());

        public static void main(String[] args) throws IOException {
                int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "5000"));
                HttpServer server = createServer(new InetSocketAddress("0.0.0.0", port));
                server.start();
                System.out.println("BiblioTrack API demarree sur le port " + port);
        }

        static HttpServer createServer(InetSocketAddress address) throws IOException {
                return createServer(address, new LivreRepository());
        }

        static HttpServer createServer(InetSocketAddress address, LivreRepository repo) throws IOException {
                HttpServer server = HttpServer.create(address, 0);
                server.createContext("/sante", exchange -> {
                        if (!"GET".equals(exchange.getRequestMethod())) {
                                envoyerJson(exchange, 405, "{\"erreur\":\"Methode non autorisee\"}");
                                return;
                        }
                        envoyerJson(exchange, 200, "{\"statut\":\"ok\"}");
                });
                server.createContext("/livres", exchange -> {
                        if (!"GET".equals(exchange.getRequestMethod())) {
                                envoyerJson(exchange, 405, "{\"erreur\":\"Methode non autorisee\"}");
                                return;
                        }

                        try {
                                envoyerJson(exchange, 200, livresEnJson(repo.lister()));
                        } catch (SQLException e) {
                                LOGGER.log(Level.SEVERE, "Impossible de lister les livres", e);
                                envoyerJson(exchange, 500, "{\"erreur\":\"Impossible de lister les livres\"}");
                        }
                });

                server.setExecutor(null);
                return server;
        }

        private static String livresEnJson(List<Livre> livres) {
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < livres.size(); i++) {
                        Livre livre = livres.get(i);
                        if (i > 0) {
                                json.append(",");
                        }
                        json.append("{\"isbn\":")
                                        .append(chaineJson(livre.isbn()))
                                        .append(",\"titre\":")
                                        .append(chaineJson(livre.titre()))
                                        .append(",\"exemplaires\":")
                                        .append(livre.exemplairesDisponibles())
                                        .append("}");
                }
                return json.append("]").toString();
        }

        private static String chaineJson(String valeur) {
                StringBuilder json = new StringBuilder(valeur.length() + 2).append('"');
                for (int i = 0; i < valeur.length(); i++) {
                        char caractere = valeur.charAt(i);
                        switch (caractere) {
                                case '"' -> json.append("\\\"");
                                case '\\' -> json.append("\\\\");
                                case '\b' -> json.append("\\b");
                                case '\f' -> json.append("\\f");
                                case '\n' -> json.append("\\n");
                                case '\r' -> json.append("\\r");
                                case '\t' -> json.append("\\t");
                                default -> {
                                        if (caractere < 0x20) {
                                                json.append(String.format("\\u%04x", (int) caractere));
                                        } else {
                                                json.append(caractere);
                                        }
                                }
                        }
                }
                return json.append('"').toString();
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