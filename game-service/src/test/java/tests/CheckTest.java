package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CheckTest {
    private final CheckDetector detector = new CheckDetector(new PieceRule());
    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("The king is in check when an enemy rook attacks it")
    void shouldDetectCheck() {
        Board board = new Board(Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("e8"), Piece.BlackRook));
        assertThat(detector.isInCheck(board, Color.White)).isTrue();
    }

    @Test
    @DisplayName("The king is not in check when a piece stands in between")
    void shouldNotDetectCheckWhenBlocked() {
        Board board = new Board(Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("e2"), Piece.WhitePawn,
                Square.of("e8"), Piece.BlackRook));
        assertThat(detector.isInCheck(board, Color.White)).isFalse();
    }

    @Test
    @DisplayName("A piece that shields the king cannot move away")
    void shouldRejectMoveThatExposesKing() {
        Position position = new Position(new Board(Map.of(Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteBishop, Square.of("e8"), Piece.BlackRook)),
                new State(Color.White, Set.of(), Optional.empty()));
        assertThatThrownBy(() -> validator.validate(position, new Move(Square.of("e2"), Square.of("d3"))))
                .isInstanceOf(MoveException.class)
                .hasMessage("You cannot leave your king in check");
    }

    @Test
    @DisplayName("The king can escape from check")
    void shouldAllowEscapingCheck() {
        Position position = new Position(new Board(Map.of(Square.of("e1"), Piece.WhiteKing,
                Square.of("e8"), Piece.BlackRook)), new State(Color.White, Set.of(), Optional.empty()));
        assertThatCode(() -> validator.validate(position, new Move(Square.of("e1"), Square.of("d1"))))
                .doesNotThrowAnyException();
    }
}

