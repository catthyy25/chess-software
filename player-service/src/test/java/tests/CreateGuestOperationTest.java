package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.operations.CreateGuestOperation;
import software.ulpgc.playerservice.infrastructure.adapters.deserialization.JsonPlayerDeserializer;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.FilePlayerStore;
import software.ulpgc.playerservice.infrastructure.adapters.serialization.JsonPlayerSerializer;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateGuestOperationTest {
    private final PlayerStore store = new FilePlayerStore(new File("players"));
    private final UseCase operation = new CreateGuestOperation(store, new JsonPlayerSerializer());

    @Test
    @DisplayName("Crear un invitado devuelve 201")
    void shouldReturnCreated() {
        assertThat(operation.execute(key -> null).status()).isEqualTo(201);
    }

    @Test
    @DisplayName("El invitado se llama Invitado- y no tiene email")
    void shouldCreateGuestWithDefaultData() {
        Player guest = guestFrom(operation.execute(key -> null));
        assertThat(guest.name()).startsWith("Invitado-");
        assertThat(guest.email()).isEmpty();
    }

    @Test
    @DisplayName("El invitado queda guardado")
    void shouldSaveGuest() {
        Player guest = guestFrom(operation.execute(key -> null));
        assertThat(store.exists(guest.id())).isTrue();
    }

    private Player guestFrom(UseCase.Output output) {
        return new JsonPlayerDeserializer().deserialize(new String(output.result()));
    }
}
