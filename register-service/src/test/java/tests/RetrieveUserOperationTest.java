package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;
import software.ulpgc.registerservice.architecture.operations.RetrieveUserOperation;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserResponseSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RetrieveUserOperationTest {
    private final UserStore store = new InMemoryUserStore();
    private final UseCase operation = new RetrieveUserOperation(store, new JsonUserDeserializer(),
            new JsonUserResponseSerializer());

    @Test
    @DisplayName("Retrieving a user returns 200 without the password")
    void shouldNotReturnPassword() {
        User user = new User("1", "Ana", 20, "ana@mail.com", "ana_1", "test-hash", UserType.Player, null);
        store.save(user.id(), new JsonUserSerializer().serialize(user));
        UseCase.Output output = operation.execute(Map.of("id", "1")::get);
        assertThat(output.status()).isEqualTo(200);
        assertThat(new String(output.result())).contains("ana_1").doesNotContain("password", "test-hash");
    }

    @Test
    @DisplayName("Retrieving a user that does not exist returns 404")
    void shouldReturnNotFoundForUnknownUser() {
        assertThat(operation.execute(Map.of("id", "unknown")::get).status()).isEqualTo(404);
    }
}
