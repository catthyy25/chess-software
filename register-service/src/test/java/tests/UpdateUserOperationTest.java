package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.ProfileEditor;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;
import software.ulpgc.registerservice.architecture.operations.UpdateUserOperation;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;
import software.ulpgc.registerservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserResponseSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdateUserOperationTest {
    private final UserStore store = new InMemoryUserStore();
    private final InMemoryPlayerGateway players = new InMemoryPlayerGateway();
    private final PasswordHasher hasher = new Sha256PasswordHasher();
    private final UseCase operation = new UpdateUserOperation(store, new JsonUserDeserializer(), new JsonUserSerializer(),
            new JsonUserResponseSerializer(), new UserValidator(), new ProfileEditor(hasher, players));

    @BeforeEach
    void saveUsers() {
        save(new User("1", "Ana", 20, "ana@mail.com", "ana_1", hasher.hash("test-password"), UserType.Spectator, "p1"));
        save(new User("2", "Leo", 21, "leo@mail.com", "leo_1", hasher.hash("test-password"), UserType.Player, null));
    }

    @Test
    @DisplayName("The owner changes name, username, email and avatar")
    void shouldUpdateProfile() {
        UseCase.Output output = operation.execute(inputWith("1", "ana_2", "new@mail.com", "test-password"));
        assertThat(output.status()).isEqualTo(200);
        assertThat(new String(output.result())).doesNotContain("password");
        assertThat(user("1")).isEqualTo(new User("1", "New name", 20, "new@mail.com", "ana_2",
                hasher.hash("test-password"), UserType.Spectator, "p1"));
        assertThat(players.players()).containsEntry("p1", "ana_2 queen");
    }

    @Test
    @DisplayName("Keeping the same username and email is not a conflict")
    void shouldAcceptOwnUsernameAndEmail() {
        assertThat(operation.execute(inputWith("1", "ana_1", "ana@mail.com", "test-password")).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("A user registered before players existed gets one")
    void shouldCreateMissingPlayer() {
        operation.execute(inputWith("2", "leo_1", "leo@mail.com", "test-password"));
        assertThat(user("2").playerId()).isEqualTo("player-1");
        assertThat(players.players()).containsEntry("player-1", "leo_1 queen");
    }

    @Test
    @DisplayName("A wrong or missing password changes nothing")
    void shouldRejectWrongPassword() {
        assertRejected(inputWith("1", "ana_2", "new@mail.com", "other-password"), 403, "Wrong password");
        assertRejected(Map.of("id", "1", "username", "ana_2")::get, 403, "Wrong password");
    }

    @Test
    @DisplayName("The username or the email of another user cannot be used")
    void shouldRejectRepeatedData() {
        assertRejected(inputWith("1", "leo_1", "ana@mail.com", "test-password"), 409, "Username already exists");
        assertRejected(inputWith("1", "ana_1", "LEO@mail.com", "test-password"), 409, "Email already exists");
    }

    @Test
    @DisplayName("Invalid data is rejected")
    void shouldRejectInvalidData() {
        assertRejected(inputWith("1", "a", "ana@mail.com", "test-password"), 400, "Invalid username");
        assertRejected(inputWith("1", "ana_1", "no-email", "test-password"), 400, "Invalid email");
    }

    @Test
    @DisplayName("An unknown user returns 404")
    void shouldRejectUnknownUser() {
        assertThat(operation.execute(inputWith("9", "ana_1", "ana@mail.com", "test-password")).status()).isEqualTo(404);
    }

    private void assertRejected(UseCase.Input input, int status, String message) {
        UseCase.Output output = operation.execute(input);
        assertThat(output.status()).isEqualTo(status);
        assertThat(new String(output.result())).isEqualTo(message);
        assertThat(user("1").username()).isEqualTo("ana_1");
        assertThat(players.players()).isEmpty();
    }

    private static UseCase.Input inputWith(String id, String username, String email, String password) {
        return Map.of("id", id, "name", "New name", "username", username, "email", email,
                "avatar", "queen", "password", password)::get;
    }

    private void save(User user) {
        store.save(user.id(), new JsonUserSerializer().serialize(user));
    }

    private User user(String id) {
        return new JsonUserDeserializer().deserialize(store.load(id));
    }
}
