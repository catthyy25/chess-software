package software.ulpgc.matchservice.infrastructure.adapters.http;

import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpGameGateway implements GameGateway {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String url;

    public HttpGameGateway(String url) {
        this.url = url;
    }

    @Override
    public String create() {
        HttpResponse<String> response = responseTo(HttpRequest.newBuilder(URI.create(url + "/games"))
                .timeout(Duration.ofSeconds(5)).POST(HttpRequest.BodyPublishers.noBody()).build());
        if (response.statusCode() != 201) throw new GameServiceException("The game could not be created");
        return response.body();
    }

    private HttpResponse<String> responseTo(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new GameServiceException("The game service is not available");
        }
    }
}
