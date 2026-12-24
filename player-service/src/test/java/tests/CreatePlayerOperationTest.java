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
    @DisplayName("Returns 400 without a name")
    void shouldRejectMissingName() {
        UseCase.Input input = key -> null;
        assertThat(operation.execute(input).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Returns 201 with a name")
    void shouldCreatePlayer() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : "";
        assertThat(operation.execute(input).status()).isEqualTo(201);
    }

    @Test
    @DisplayName("Returns 400 with a malformed email")
    void shouldRejectInvalidEmail() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : key.equals("email") ? "no-es-email" : "";
        assertThat(operation.execute(input).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Returns 201 with a valid email")
    void shouldAcceptValidEmail() {
        UseCase.Input input = key -> key.equals("name") ? "Ana" : key.equals("email") ? "ana@mail.com" : "";
        assertThat(operation.execute(input).status()).isEqualTo(201);
    }
}