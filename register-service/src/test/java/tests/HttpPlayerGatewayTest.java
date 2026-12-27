package tests;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.exceptions.PlayerServiceException;
import software.ulpgc.registerservice.infrastructure.adapters.http.HttpPlayerGateway;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpPlayerGatewayTest {
    private final List<String> received = new ArrayList<>();
    private final Javalin server = Javalin.create(config -> {
        config.routes.post("/players", context -> answer(context, 201));
        config.routes.put("/players/p1", context -> answer(context, 200));
    }).start(0);
    private final HttpPlayerGateway gateway = new HttpPlayerGateway("http://localhost:" + server.port());

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("Creating a player returns its id")
    void shouldReturnPlayerId() {
        assertThat(gateway.create("ana_1")).isEqualTo("p1");
        assertThat(received).containsExactly("POST ana_1 default.png");
    }

    @Test
    @DisplayName("Updating a player sends its name and avatar")
    void shouldSendNameAndAvatar() {
        gateway.update("p1", "ana & leo", "queen");
        assertThat(received).containsExactly("PUT ana & leo queen");
    }

    @Test
    @DisplayName("An unknown player is an error")
    void shouldFailWithUnknownPlayer() {
        assertThatThrownBy(() -> gateway.update("p2", "ana_1", "queen")).isInstanceOf(PlayerServiceException.class);
    }

    @Test
    @DisplayName("Fails when player-service is not available")
    void shouldFailWithoutPlayerService() {
        server.stop();
        assertThatThrownBy(() -> gateway.create("ana_1")).hasMessage("The player service is not available");
    }

    private void answer(Context context, int status) {
        received.add(context.method() + " " + context.queryParam("name") + " " + context.queryParam("avatar"));
        context.status(status).result("{\"id\":\"p1\"}");
    }
}
