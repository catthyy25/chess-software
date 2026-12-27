package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.UserFactory;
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
    private static final UseCase.Input VALID_USER = inputWith("ana_1", "ana@mail.com");
    private final UserStore store = new InMemoryUserStore();
    private final InMemoryPlayerGateway players = new InMemoryPlayerGateway();
    private final UseCase operation = new RegisterUserOperation(store, new JsonUserSerializer(),
            new JsonUserResponseSerializer(), new UserFactory(new Sha256PasswordHasher(), players), new UserValidator());

    @Test
    @DisplayName("Registering returns 201 and the user without the password")
    void shouldNotReturnPassword() {
        UseCase.Output output = operation.execute(VALID_USER);
        assertThat(output.status()).isEqualTo(201);
        assertThat(new String(output.result())).contains("ana_1").doesNotContain("password");
    }

    @Test
    @DisplayName("The saved user keeps the password hash")
    void shouldSavePasswordHash() {
        User created = userFrom(new String(operation.execute(VALID_USER).result()));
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
        operation.execute(VALID_USER);
        assertRejected(operation.execute(inputWith("ana_1", "other@mail.com")), "Username already exists");
    }

    @Test
    @DisplayName("Registering an email twice returns 409")
    void shouldRejectRepeatedEmail() {
        operation.execute(VALID_USER);
        assertRejected(operation.execute(inputWith("ana_2", "ana@mail.com")), "Email already exists");
    }

    @Test
    @DisplayName("Upper and lower case do not make an email different")
    void shouldRejectRepeatedEmailIgnoringCase() {
        operation.execute(VALID_USER);
        assertRejected(operation.execute(inputWith("ana_2", "ANA@Mail.com")), "Email already exists");
    }

    @Test
    @DisplayName("Registering another username and email returns 201")
    void shouldAcceptDifferentUser() {
        operation.execute(VALID_USER);
        assertThat(operation.execute(inputWith("ana_2", "other@mail.com")).status()).isEqualTo(201);
    }

    @Test
    @DisplayName("Players and spectators both get a player with their username")
    void shouldCreatePlayerForEveryType() {
        operation.execute(VALID_USER);
        operation.execute(inputWith("leo_1", "leo@mail.com", "Spectator"));
        assertThat(players.players()).containsValues("ana_1", "leo_1");
    }

    @Test
    @DisplayName("A rejected registration does not create a player")
    void shouldNotCreatePlayerWhenRejected() {
        operation.execute(VALID_USER);
        operation.execute(VALID_USER);
        assertThat(players.players()).hasSize(1);
    }

    private static UseCase.Input inputWith(String username, String email) {
        return inputWith(username, email, "Player");
    }

    private static UseCase.Input inputWith(String username, String email, String type) {
        return Map.of("name", "Ana", "age", "20", "email", email, "username", username,
                "password", "test-password", "type", type)::get;
    }

    private void assertRejected(UseCase.Output output, String message) {
        assertThat(output.status()).isEqualTo(409);
        assertThat(new String(output.result())).isEqualTo(message);
    }

    private User userFrom(String json) {
        return new JsonUserDeserializer().deserialize(json);
    }
}
