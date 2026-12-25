package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void healthEndpointReturnsOk() throws Exception {
        HttpServer server = App.createServer(new InetSocketAddress("127.0.0.1", 0));
        try {
            server.start();
            URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/sante");
            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals("{\"statut\":\"ok\"}", response.body());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void livresEndpointReturnsBooksAsJsonAndRejectsOtherMethods() throws Exception {
        LivreRepository repository = new LivreRepository() {
            @Override
            public List<Livre> lister() {
                return List.of(
                        new Livre("978-1", "Titre avec \"guillemets\"", 2),
                        new Livre("978-2", "Deuxieme livre", 0));
            }
        };
        HttpServer server = App.createServer(new InetSocketAddress("127.0.0.1", 0), repository);

        try {
            server.start();
            URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/livres");
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> getResponse = client.send(
                    HttpRequest.newBuilder(uri).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, getResponse.statusCode());
            assertEquals(
                    "[{\"isbn\":\"978-1\",\"titre\":\"Titre avec \\\"guillemets\\\"\",\"exemplaires\":2},"
                            + "{\"isbn\":\"978-2\",\"titre\":\"Deuxieme livre\",\"exemplaires\":0}]",
                    getResponse.body());

            HttpResponse<String> postResponse = client.send(
                    HttpRequest.newBuilder(uri).POST(HttpRequest.BodyPublishers.noBody()).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(405, postResponse.statusCode());
            assertEquals("{\"erreur\":\"Methode non autorisee\"}", postResponse.body());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void loanEndpointsAcceptPostQueryParameters() throws Exception {
        AtomicReference<String> dernierEmprunt = new AtomicReference<>();
        AtomicReference<String> dernierRetour = new AtomicReference<>();
        LivreRepository repository = new LivreRepository() {
            @Override
            public void emprunter(String isbn, String emprunteur) {
                dernierEmprunt.set(isbn + "|" + emprunteur);
            }

            @Override
            public void retourner(String isbn, String emprunteur) {
                dernierRetour.set(isbn + "|" + emprunteur);
            }
        };
        HttpServer server = App.createServer(new InetSocketAddress("127.0.0.1", 0), repository);

        try {
            server.start();
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> emprunt = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/emprunter?isbn=978-1&emprunteur=Sanae%20Hrc"))
                            .POST(HttpRequest.BodyPublishers.noBody())
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, emprunt.statusCode());
            assertEquals("{\"statut\":\"emprunt enregistre\"}", emprunt.body());
            assertEquals("978-1|Sanae Hrc", dernierEmprunt.get());

            HttpResponse<String> retour = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/retourner?isbn=978-1&emprunteur=Sanae%20Hrc"))
                            .POST(HttpRequest.BodyPublishers.noBody())
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, retour.statusCode());
            assertEquals("{\"statut\":\"retour enregistre\"}", retour.body());
            assertEquals("978-1|Sanae Hrc", dernierRetour.get());

            HttpResponse<String> mauvaiseMethode = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/emprunter?isbn=978-1&emprunteur=Sanae"))
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(405, mauvaiseMethode.statusCode());
        } finally {
            server.stop(0);
        }
    }
}
