package ma.etude.bibliotrack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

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
}
