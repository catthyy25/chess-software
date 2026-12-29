package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;

import static org.assertj.core.api.Assertions.assertThat;

public class SeatKeysTest {
    private final SeatKeys keys = new SeatKeys(new InMemoryKeyStore());
    private final Match match = Match.createdBy("ana", Color.White, "111111").joinedBy("leo", "game-1");
    private final String key = keys.give("111111", "ana");

    @Test
    @DisplayName("A key opens only the seat it was given for")
    void shouldOpenOwnSeat() {
        assertThat(keys.open(match, "ana", key)).isTrue();
        assertThat(keys.open(match, "leo", key)).isFalse();
        assertThat(keys.open(match, "eva", keys.give("111111", "eva"))).isFalse();
    }

    @Test
    @DisplayName("Knowing the player is not enough")
    void shouldRequireKey() {
        assertThat(keys.open(match, "ana", null)).isFalse();
        assertThat(keys.open(match, "ana", "invented")).isFalse();
        assertThat(keys.open(match, null, key)).isFalse();
    }

    @Test
    @DisplayName("Each seat has a different key")
    void shouldGiveDifferentKeys() {
        assertThat(keys.give("111111", "leo")).isNotEqualTo(key);
    }
}
