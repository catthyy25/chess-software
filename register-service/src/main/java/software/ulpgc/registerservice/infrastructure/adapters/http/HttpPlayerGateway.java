package software.ulpgc.registerservice.infrastructure.adapters.http;

import com.google.gson.Gson;
import software.ulpgc.registerservice.architecture.exceptions.PlayerServiceException;
import software.ulpgc.registerservice.architecture.ports.PlayerGateway;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

public class HttpPlayerGateway implements PlayerGateway {
    private static final String DEFAULT_AVATAR = "default.png";
    private final HttpClient client = HttpClient.newHttpClient();
    private final String url;

    public HttpPlayerGateway(String url) {
        this.url = url;
    }

    @Override
    public String create(String name) {
        return new Gson().fromJson(send("POST", "/players", name, DEFAULT_AVATAR), PlayerResponse.class).id();
    }

    @Override
    public void update(String id, String name, String avatar) {
        send("PUT", "/players/" + encoded(id), name, Optional.ofNullable(avatar).orElse(""));
    }

    private String send(String method, String path, String name, String avatar) {
        URI uri = URI.create(url + path + "?name=" + encoded(name) + "&avatar=" + encoded(avatar));
        HttpResponse<String> response = responseTo(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                .method(method, HttpRequest.BodyPublishers.noBody()).build());
        if (response.statusCode() >= 400) throw new PlayerServiceException("The player could not be saved");
        return response.body();
    }

    private HttpResponse<String> responseTo(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new PlayerServiceException("The player service is not available");
        }
    }

    private static String encoded(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record PlayerResponse(String id) {
    }
}
