package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class PromotionTest {

    @Test
    @DisplayName("A white pawn that reaches rank 8 becomes a queen")
    void shouldPromoteWhitePawn() {
        Position position = new Position(new Board(Map.of(Square.of("a7"), Piece.WhitePawn)),
                new State(Color.White, Set.of(), Optional.empty()));
        Position after = position.apply(new Move(Square.of("a7"), Square.of("a8")));
        assertThat(after.board().pieceAt(Square.of("a8"))).isEqualTo(Piece.WhiteQueen);
    }

    @Test
    @DisplayName("A black pawn that reaches rank 1 becomes a queen")
    void shouldPromoteBlackPawn() {
        Position position = new Position(new Board(Map.of(Square.of("h2"), Piece.BlackPawn)),
                new State(Color.Black, Set.of(), Optional.empty()));
        Position after = position.apply(new Move(Square.of("h2"), Square.of("h1")));
        assertThat(after.board().pieceAt(Square.of("h1"))).isEqualTo(Piece.BlackQueen);
    }

    @Test
    @DisplayName("A pawn that has not reached the last rank stays a pawn")
    void shouldNotPromoteBeforeLastRank() {
        Position after = Position.initial().apply(new Move(Square.of("e2"), Square.of("e4")));
        assertThat(after.board().pieceAt(Square.of("e4"))).isEqualTo(Piece.WhitePawn);
    }

    @Test
    @DisplayName("A white pawn can promote to a knight")
    void shouldPromoteWhitePawnToKnight() {
        Position position = new Position(new Board(Map.of(Square.of("a7"), Piece.WhitePawn)),
                new State(Color.White, Set.of(), Optional.empty()));
        Position after = position.apply(new Move(Square.of("a7"), Square.of("a8"), 'n'));
        assertThat(after.board().pieceAt(Square.of("a8"))).isEqualTo(Piece.WhiteKnight);
    }

    @Test
    @DisplayName("A black pawn can promote to a rook")
    void shouldPromoteBlackPawnToRook() {
        Position position = new Position(new Board(Map.of(Square.of("h2"), Piece.BlackPawn)),
                new State(Color.Black, Set.of(), Optional.empty()));
        Position after = position.apply(new Move(Square.of("h2"), Square.of("h1"), 'r'));
        assertThat(after.board().pieceAt(Square.of("h1"))).isEqualTo(Piece.BlackRook);
    }
}
