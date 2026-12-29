package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.PresenceMonitor;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.CheckPresenceOperation;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.PresenceStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.InMemoryPresenceStore;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckPresenceOperationTest {
    private final MatchStore store = new InMemoryMatchStore();
    private final SeatKeys keys = new SeatKeys(new InMemoryKeyStore());
    private final PresenceStore moments = new InMemoryPresenceStore();

    @BeforeEach
    void saveMatches() {
        Match open = Match.createdBy("ana", Color.White, "111111");
        store.save("111111", new JsonMatchSerializer().serialize(open));
        store.save("222222", new JsonMatchSerializer().serialize(Match.createdBy("ana", Color.White, "222222").joinedBy("leo", "game-1")));
    }

    @Test
    @DisplayName("A friend who keeps asking is connected")
    void shouldBeConnected() {
        ask("222222", "leo", 0);
        assertThat(resultOf(ask("222222", "ana", 10))).isEqualTo("connected");
    }

    @Test
    @DisplayName("A friend who stops asking is disconnected, and can come back")
    void shouldBeDisconnected() {
        ask("222222", "leo", 0);
        assertThat(resultOf(ask("222222", "ana", 20))).isEqualTo("disconnected");
        ask("222222", "leo", 21);
        assertThat(resultOf(ask("222222", "ana", 22))).isEqualTo("connected");
    }

    @Test
    @DisplayName("A friend who has never asked has some time to arrive")
    void shouldWaitForFriend() {
        assertThat(resultOf(ask("222222", "ana", 0))).isEqualTo("connected");
        assertThat(resultOf(ask("222222", "ana", 20))).isEqualTo("disconnected");
    }

    @Test
    @DisplayName("Asking needs a started match and the key of the seat")
    void shouldRejectInvalidRequests() {
        assertThat(ask("999999", "ana", 0).status()).isEqualTo(404);
        assertThat(ask("222222", "eva", 0).status()).isEqualTo(403);
        assertThat(ask("111111", "ana", 0).status()).isEqualTo(409);
    }

    private UseCase.Output ask(String code, String player, int second) {
        Clock clock = Clock.fixed(Instant.ofEpochSecond(second), ZoneOffset.UTC);
        return new CheckPresenceOperation(store, new JsonMatchDeserializer(), keys, new PresenceMonitor(moments, clock))
                .execute(Map.of("code", code, "playerId", player, "key", keys.give(code, player))::get);
    }

    private String resultOf(UseCase.Output output) {
        return new String(output.result());
    }
}
