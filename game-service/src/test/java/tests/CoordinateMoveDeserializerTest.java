package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.CoordinateMoveDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CoordinateMoveDeserializerTest {
    private CoordinateMoveDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new CoordinateMoveDeserializer();
    }

    @Test
    @DisplayName("Should deserialize a move in coordinate notation")
    void shouldDeserializeMove() throws MoveException {
        Move move = deserializer.deserialize("e2e4");
        assertThat(move.from()).isEqualTo(Square.of("e2"));
        assertThat(move.to()).isEqualTo(Square.of("e4"));
    }

    @Test
    @DisplayName("Should deserialize a knight move")
    void shouldDeserializeKnightMove() throws MoveException {
        Move move = deserializer.deserialize("g1f3");
        assertThat(move).isEqualTo(new Move(Square.of("g1"), Square.of("f3")));
    }

    @Test
    @DisplayName("Should reject text with the wrong length")
    void shouldRejectWrongLength() {
        assertThatThrownBy(() -> deserializer.deserialize("e2"))
                .isInstanceOf(MoveException.class);
        assertThatThrownBy(() -> deserializer.deserialize("e2e4qq"))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Should reject empty text")
    void shouldRejectEmptyText() {
        assertThatThrownBy(() -> deserializer.deserialize(""))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Should reject squares that do not exist")
    void shouldRejectInvalidSquares() {
        assertThatThrownBy(() -> deserializer.deserialize("z9z9"))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Should read the piece chosen for promotion")
    void shouldDeserializePromotionChoice() throws MoveException {
        assertThat(deserializer.deserialize("e7e8n").promotion()).isEqualTo('n');
    }

    @Test
    @DisplayName("Promotes to a queen when no letter is given")
    void shouldDefaultPromotionToQueen() throws MoveException {
        assertThat(deserializer.deserialize("e7e8").promotion()).isEqualTo('q');
    }

    @Test
    @DisplayName("Should reject an invalid promotion piece")
    void shouldRejectInvalidPromotionChoice() {
        assertThatThrownBy(() -> deserializer.deserialize("e7e8k"))
                .isInstanceOf(MoveException.class);
    }

}