package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.operations.UpdatePlayerOperation;
import software.ulpgc.playerservice.infrastructure.adapters.deserialization.JsonPlayerDeserializer;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.FilePlayerStore;
import software.ulpgc.playerservice.infrastructure.adapters.serialization.JsonPlayerSerializer;

import java.io.File;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdatePlayerOperationTest {
    private final PlayerStore store = new FilePlayerStore(new File("players"));
    private final UseCase operation = new UpdatePlayerOperation(store, new JsonPlayerSerializer(), new JsonPlayerDeserializer());
    private final String id = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        store.save(id, new JsonPlayerSerializer().serialize(new Player(id, "Ana", "cat.png", "ana@mail.com")));
    }

    @Test
    @DisplayName("Changing the avatar keeps the name")
    void shouldUpdateAvatarAndKeepName() {
        UseCase.Output output = operation.execute(Map.of("id", id, "avatar", "dog.png")::get);
        Player updated = new JsonPlayerDeserializer().deserialize(new String(output.result()));
        assertThat(output.status()).isEqualTo(200);
        assertThat(updated.avatar()).isEqualTo("dog.png");
        assertThat(updated.name()).isEqualTo("Ana");
    }

    @Test
    @DisplayName("A blank name does not erase the previous name")
    void shouldKeepNameWhenBlank() {
        UseCase.Output output = operation.execute(Map.of("id", id, "name", " ")::get);
        Player updated = new JsonPlayerDeserializer().deserialize(new String(output.result()));
        assertThat(updated.name()).isEqualTo("Ana");
    }

    @Test
    @DisplayName("Updating a player that does not exist returns 404")
    void shouldReturnNotFoundForUnknownPlayer() {
        assertThat(operation.execute(Map.of("id", "noexiste")::get).status()).isEqualTo(404);
    }
}
