package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenBoardDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenGameDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenPositionDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenStateDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class FenGameDeserializerTest {
    private static final String INITIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String AFTER_E4 = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1";

    private FenGameDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new FenGameDeserializer(
                new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
    }

    @Test
    @DisplayName("Should deserialize an empty game when the text is empty")
    void shouldDeserializeEmptyGame() {
        Game game = deserializer.deserialize("");
        assertThat(game).isEmpty();
    }

    @Test
    @DisplayName("Should deserialize a game with a single position")
    void shouldDeserializeSinglePosition() {
        Game game = deserializer.deserialize(INITIAL);
        assertThat(game).hasSize(1);
        assertThat(game.iterator().next().board()).isEqualTo(Board.initial());
    }

    @Test
    @DisplayName("Should deserialize several positions, one per line, in order")
    void shouldDeserializeSeveralPositionsInOrder() {
        Game game = deserializer.deserialize(INITIAL + "\n" + AFTER_E4);
        assertThat(game)
                .hasSize(2)
                .extracting(position -> position.state().side())
                .containsExactly(Color.White, Color.Black);
    }

    @Test
    @DisplayName("Should ignore blank lines")
    void shouldIgnoreBlankLines() {
        Game game = deserializer.deserialize("\n" + INITIAL + "\n\n" + AFTER_E4 + "\n");
        assertThat(game).hasSize(2);
    }

    @Test
    @DisplayName("Should reject positions with invalid symbols")
    void shouldRejectInvalidPositions() {
        assertThatThrownBy(() -> deserializer.deserialize(INITIAL + "\nx7/8/8/8/8/8/8/8 w - - 0 1"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}