package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.JoinMatchOperation;
import software.ulpgc.matchservice.architecture.ports.GameGateway;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JoinMatchOperationTest {
    private final MatchStore store = new InMemoryMatchStore();
    private final SeatKeys keys = new SeatKeys(new InMemoryKeyStore());

    @BeforeEach
    void saveMatches() {
        save(Match.createdBy("ana", Color.White, "111111"));
        save(Match.createdBy("ana", Color.Black, "222222"));
    }

    @Test
    @DisplayName("The friend gets the other color and the game starts")
    void shouldJoinWithTheOtherColor() {
        assertThat(join("111111", "leo").status()).isEqualTo(200);
        assertThat(join("222222", "leo").status()).isEqualTo(200);
        assertThat(saved("111111")).isEqualTo(new Match("111111", "ana", "leo", "game-1", null, null));
        assertThat(saved("222222")).isEqualTo(new Match("222222", "leo", "ana", "game-1", null, null));
    }

    @Test
    @DisplayName("The friend receives a key, and it is not saved with the match")
    void shouldGiveKey() {
        assertThat(new String(join("111111", "leo").result())).contains("\"key\"");
        assertThat(store.load("111111")).doesNotContain("key");
    }

    @Test
    @DisplayName("Nobody else can join a full match")
    void shouldRejectThirdPlayer() {
        join("111111", "leo");
        assertThat(join("111111", "eva").status()).isEqualTo(409);
        assertThat(saved("111111").black()).isEqualTo("leo");
    }

    @Test
    @DisplayName("The creator cannot join their own match")
    void shouldRejectCreator() {
        assertThat(join("111111", "ana").status()).isEqualTo(409);
        assertThat(saved("111111").isFull()).isFalse();
    }

    @Test
    @DisplayName("Joining needs a player and an existing code")
    void shouldRejectInvalidData() {
        assertThat(join("999999", "leo").status()).isEqualTo(404);
        assertThat(join("111111", "").status()).isEqualTo(400);
    }

    @Test
    @DisplayName("The match stays open if the game service is off")
    void shouldKeepMatchOpen() {
        GameGateway off = new InMemoryGameGateway() {
            @Override
            public String create() {
                throw new GameServiceException("The game service is not available");
            }
        };
        assertThatThrownBy(() -> join(off, "111111", "leo")).isInstanceOf(GameServiceException.class);
        assertThat(saved("111111").isFull()).isFalse();
    }

    private UseCase.Output join(String code, String player) {
        return join(new InMemoryGameGateway(), code, player);
    }

    private UseCase.Output join(GameGateway games, String code, String player) {
        return new JoinMatchOperation(store, new JsonMatchDeserializer(), new JsonMatchSerializer(), games, keys)
                .execute(Map.of("code", code, "playerId", player)::get);
    }

    private void save(Match match) {
        store.save(match.code(), new JsonMatchSerializer().serialize(match));
    }

    private Match saved(String code) {
        return new JsonMatchDeserializer().deserialize(store.load(code));
    }
}
