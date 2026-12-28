package software.ulpgc.matchservice.infrastructure.adapters.http;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.operations.Response;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class HttpGameGateway implements GameGateway {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String url;

    public HttpGameGateway(String url) {
        this.url = url;
    }

    @Override
    public String create() {
        UseCase.Output output = send("POST", "/games");
        if (output.status() != 201) throw new GameServiceException("The game could not be created");
        return new String(output.result());
    }

    @Override
    public String status(String gameId) {
        UseCase.Output output = send("GET", "/games/" + gameId + "/status");
        if (output.status() != 200) throw new GameServiceException("The game status could not be read");
        return new String(output.result());
    }

    @Override
    public UseCase.Output move(String gameId, String move, Color color) {
        return send("PUT", "/games/" + gameId + "/" + URLEncoder.encode(move, StandardCharsets.UTF_8) + "?color=" + color);
    }

    @Override
    public UseCase.Output resign(String gameId, Color color) {
        return send("POST", "/games/" + gameId + "/resignation?color=" + color);
    }

    private UseCase.Output send(String method, String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + path)).timeout(Duration.ofSeconds(5))
                .method(method, HttpRequest.BodyPublishers.noBody()).build();
        try {
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            return new Response(response.statusCode(), response.body());
        } catch (IOException | InterruptedException e) {
            throw new GameServiceException("The game service is not available");
        }
    }
}
