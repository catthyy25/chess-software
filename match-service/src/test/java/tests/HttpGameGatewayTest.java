package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.operations.Response;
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

    @Test
    @DisplayName("Moving and resigning send the color, and the answer is returned")
    void shouldSendColor() {
        Javalin server = Javalin.create(config -> {
            config.routes.put("/games/g1/{move}", c -> c.status(400).result(c.pathParam("move") + " " + c.queryParam("color")));
            config.routes.post("/games/g1/resignation", c -> c.result("resign " + c.queryParam("color")));
        }).start(0);
        try {
            HttpGameGateway gateway = new HttpGameGateway("http://localhost:" + server.port());
            assertThat(gateway.move("g1", "e2e4", Color.White)).usingRecursiveComparison()
                    .isEqualTo(new Response(400, "e2e4 White".getBytes()));
            assertThat(new String(gateway.resign("g1", Color.Black).result())).isEqualTo("resign Black");
        } finally {
            server.stop();
        }
    }

    @Test
    @DisplayName("The status is returned, and an unknown game is reported")
    void shouldReadStatus() {
        Javalin server = Javalin.create(config -> config.routes.get("/games/g1/status", c -> c.result("checkmate"))).start(0);
        try {
            HttpGameGateway gateway = new HttpGameGateway("http://localhost:" + server.port());
            assertThat(gateway.status("g1")).isEqualTo("checkmate");
            assertThatThrownBy(() -> gateway.status("g2")).isInstanceOf(GameServiceException.class);
        } finally {
            server.stop();
        }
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
