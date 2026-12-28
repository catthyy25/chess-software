package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.ProfileEditor;
import software.ulpgc.registerservice.architecture.exceptions.PlayerServiceException;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;
import software.ulpgc.registerservice.architecture.operations.DeleteUserOperation;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.PlayerGateway;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;
import software.ulpgc.registerservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DeleteUserOperationTest {
    private final UserStore store = new InMemoryUserStore();
    private final InMemoryPlayerGateway players = new InMemoryPlayerGateway();
    private final PasswordHasher hasher = new Sha256PasswordHasher();

    @BeforeEach
    void saveUsers() {
        save("1", "ana_1", "p1");
        save("2", "leo_1", null);
    }

    @Test
    @DisplayName("Deleting an account keeps its player without the name")
    void shouldDeleteUserAndKeepPlayer() {
        assertThat(delete(players, "1", "test-password").status()).isEqualTo(204);
        assertThat(store.exists("1")).isFalse();
        assertThat(store.exists("2")).isTrue();
        assertThat(players.players()).containsExactly(Map.entry("p1", "Deleted player default.png"));
    }

    @Test
    @DisplayName("An account without player can be deleted")
    void shouldDeleteUserWithoutPlayer() {
        assertThat(delete(players, "2", "test-password").status()).isEqualTo(204);
        assertThat(store.exists("2")).isFalse();
        assertThat(players.players()).isEmpty();
    }

    @Test
    @DisplayName("A wrong password deletes nothing")
    void shouldRejectWrongPassword() {
        assertThat(delete(players, "1", "other-password").status()).isEqualTo(403);
        assertThat(store.exists("1")).isTrue();
        assertThat(players.players()).isEmpty();
    }

    @Test
    @DisplayName("An unknown user returns 404")
    void shouldRejectUnknownUser() {
        assertThat(delete(players, "9", "test-password").status()).isEqualTo(404);
    }

    @Test
    @DisplayName("The account is kept when player-service is not available")
    void shouldKeepUserWithoutPlayerService() {
        assertThatThrownBy(() -> delete(new UnavailablePlayerGateway(), "1", "test-password"))
                .isInstanceOf(PlayerServiceException.class);
        assertThat(store.exists("1")).isTrue();
    }

    private UseCase.Output delete(PlayerGateway gateway, String id, String password) {
        return new DeleteUserOperation(store, new JsonUserDeserializer(), new ProfileEditor(hasher, gateway))
                .execute(Map.of("id", id, "password", password)::get);
    }

    private void save(String id, String username, String playerId) {
        store.save(id, new JsonUserSerializer().serialize(new User(id, "Name", 20, username + "@mail.com", username,
                hasher.hash("test-password"), UserType.Player, playerId)));
    }

    private static class UnavailablePlayerGateway implements PlayerGateway {
        @Override
        public String create(String name) {
            throw new PlayerServiceException("The player service is not available");
        }

        @Override
        public void update(String id, String name, String avatar) {
            throw new PlayerServiceException("The player service is not available");
        }
    }
}
