package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenBoardDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class FenBoardDeserializerTest {
    private FenBoardDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new FenBoardDeserializer();
    }

    @Test
    @DisplayName("Should correctly deserialize the initial chess position")
    void shouldDeserializeInitialBoard() {
        String fenInitial = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board expectedBoard = Board.initial();
        Board actualBoard = deserializer.deserialize(fenInitial);
        assertThat(actualBoard).isEqualTo(expectedBoard);
    }

    @Test
    @DisplayName("Should deserialize an empty board when the FEN has 8 empty ranks")
    void shouldDeserializeEmptyBoard() {
        Board board = deserializer.deserialize("8/8/8/8/8/8/8/8");
        assertThat(board).isNotNull();
        assertThat(board.pieces()).isEmpty();
    }

    @Test
    @DisplayName("Should deserialize a custom position with few pieces")
    void shouldDeserializeCustomPosition() {
        Board actualBoard = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
        assertThat(actualBoard.pieces())
                .hasSize(2)
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    @DisplayName("Should ignore FEN metadata (turn, castling rights...) and read only the board")
    void shouldIgnoreFenMetadata() {
        Board actualBoard = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 b KQkq e3 5 12");
        assertThat(actualBoard.pieces())
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    @DisplayName("Should reject invalid symbols")
    void shouldRejectInvalidSymbols() {
        assertThatThrownBy(() -> deserializer.deserialize("x7/8/8/8/8/8/8/8"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}