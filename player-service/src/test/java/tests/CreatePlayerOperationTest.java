package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.operations.CreatePlayerOperation;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.FilePlayerStore;
import software.ulpgc.playerservice.infrastructure.adapters.serialization.JsonPlayerSerializer;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;

public class CreatePlayerOperationTest {
    private final UseCase operation = new CreatePlayerOperation(
            new FilePlayerStore(new File("players")), new JsonPlayerSerializer());

    @Test
    @DisplayName("Sin nombre devuelve 400")
    void shouldRejectMissingName() {
        UseCase.Input input = key -> null;
        assertThat(operation.execute(input).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Con nombre devuelve 201")
    void shouldCreatePlayer() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : "";
        assertThat(operation.execute(input).status()).isEqualTo(201);
    }

    @Test
    @DisplayName("Con email mal escrito devuelve 400")
    void shouldRejectInvalidEmail() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : key.equals("email") ? "no-es-email" : "";
        assertThat(operation.execute(input).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Con email correcto devuelve 201")
    void shouldAcceptValidEmail() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : key.equals("email") ? "ana@mail.com" : "";
        assertThat(operation.execute(input).status()).isEqualTo(201);
    }
}