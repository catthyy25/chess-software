package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.operations.RegisterUserOperation;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;
import software.ulpgc.registerservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserResponseSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RegisterUserOperationTest {
    private static final UseCase.Input ANA = Map.of("name", "Ana", "age", "20", "email", "ana@mail.com",
            "username", "ana_1", "password", "test-password", "type", "Player")::get;
    private final UserStore store = new InMemoryUserStore();
    private final UseCase operation = new RegisterUserOperation(store, new JsonUserSerializer(),
            new JsonUserResponseSerializer(), new Sha256PasswordHasher(), new UserValidator());

    @Test
    @DisplayName("Registering returns 201 and the user without the password")
    void shouldNotReturnPassword() {
        UseCase.Output output = operation.execute(ANA);
        assertThat(output.status()).isEqualTo(201);
        assertThat(new String(output.result())).contains("ana_1").doesNotContain("password");
    }

    @Test
    @DisplayName("The saved user keeps the password hash")
    void shouldSavePasswordHash() {
        User created = userFrom(new String(operation.execute(ANA).result()));
        assertThat(userFrom(store.load(created.id())).password())
                .isEqualTo(new Sha256PasswordHasher().hash("test-password"));
    }

    @Test
    @DisplayName("Registering without data returns 400")
    void shouldRejectMissingData() {
        assertThat(operation.execute(key -> null).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Registering a username twice returns 409")
    void shouldRejectRepeatedUsername() {
        operation.execute(ANA);
        assertThat(operation.execute(ANA).status()).isEqualTo(409);
    }

    private User userFrom(String json) {
        return new JsonUserDeserializer().deserialize(json);
    }
}
