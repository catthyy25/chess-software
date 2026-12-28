package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.infrastructure.adapters.http.HttpGameGateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpGameGatewayTest {

    @Test
    @DisplayName("Creating a game returns its id")
    void shouldCreateGame() {
        assertThat(idWhenAnswering(201)).isEqualTo("game-1");
    }

    @Test
    @DisplayName("An error of the game service is reported")
    void shouldReportError() {
        assertThatThrownBy(() -> idWhenAnswering(500)).isInstanceOf(GameServiceException.class);
    }

    @Test
    @DisplayName("A stopped game service is reported")
    void shouldReportStoppedService() {
        assertThatThrownBy(() -> new HttpGameGateway("http://localhost:1").create())
                .isInstanceOf(GameServiceException.class)
                .hasMessage("The game service is not available");
    }

    private String idWhenAnswering(int status) {
        Javalin server = Javalin.create(config -> config.routes.post("/games", c -> c.status(status).result("game-1"))).start(0);
        try {
            return new HttpGameGateway("http://localhost:" + server.port()).create();
        } finally {
            server.stop();
        }
    }
}
