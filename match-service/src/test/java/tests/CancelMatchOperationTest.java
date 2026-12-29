package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.CancelMatchOperation;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CancelMatchOperationTest {
    private final MatchStore store = new InMemoryMatchStore();
    private final SeatKeys keys = new SeatKeys(new InMemoryKeyStore());

    @BeforeEach
    void saveMatches() {
        Match open = Match.createdBy("ana", Color.White, "111111");
        store.save("111111", new JsonMatchSerializer().serialize(open));
        store.save("222222", new JsonMatchSerializer().serialize(Match.createdBy("ana", Color.White, "222222").joinedBy("leo", "game-1")));
    }

    @Test
    @DisplayName("The creator can cancel while waiting")
    void shouldCancelMatch() {
        assertThat(statusOfCancelling("111111", "ana")).isEqualTo(204);
        assertThat(store.exists("111111")).isFalse();
    }

    @Test
    @DisplayName("Other people cannot cancel")
    void shouldRejectStranger() {
        assertThat(statusOfCancelling("111111", "eva")).isEqualTo(403);
        assertThat(store.exists("111111")).isTrue();
    }

    @Test
    @DisplayName("Nobody can cancel for the creator without their key")
    void shouldRejectImpostor() {
        assertThat(new CancelMatchOperation(store, new JsonMatchDeserializer(), keys)
                .execute(Map.of("code", "111111", "playerId", "ana", "key", "invented")::get).status()).isEqualTo(403);
        assertThat(store.exists("111111")).isTrue();
    }

    @Test
    @DisplayName("A started match cannot be cancelled")
    void shouldRejectStartedMatch() {
        assertThat(statusOfCancelling("222222", "ana")).isEqualTo(409);
        assertThat(store.exists("222222")).isTrue();
    }

    @Test
    @DisplayName("An unknown match cannot be cancelled")
    void shouldRejectUnknownMatch() {
        assertThat(statusOfCancelling("999999", "ana")).isEqualTo(404);
    }

    private int statusOfCancelling(String code, String player) {
        return new CancelMatchOperation(store, new JsonMatchDeserializer(), keys)
                .execute(Map.of("code", code, "playerId", player, "key", keys.give(code, player))::get).status();
    }
}
