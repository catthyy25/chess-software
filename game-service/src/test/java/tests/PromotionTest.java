package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class PromotionTest {

    @Test
    @DisplayName("El peón blanco que llega a la fila 8 se convierte en dama")
    void shouldPromoteWhitePawn() {
        Position position = new Position(new Board(Map.of(Square.of("a7"), Piece.WhitePawn)),
                new State(Color.White, Set.of()));
        Position after = position.apply(new Move(Square.of("a7"), Square.of("a8")));
        assertThat(after.board().pieceAt(Square.of("a8"))).isEqualTo(Piece.WhiteQueen);
    }

    @Test
    @DisplayName("El peón negro que llega a la fila 1 se convierte en dama")
    void shouldPromoteBlackPawn() {
        Position position = new Position(new Board(Map.of(Square.of("h2"), Piece.BlackPawn)),
                new State(Color.Black, Set.of()));
        Position after = position.apply(new Move(Square.of("h2"), Square.of("h1")));
        assertThat(after.board().pieceAt(Square.of("h1"))).isEqualTo(Piece.BlackQueen);
    }

    @Test
    @DisplayName("Un peón que no llega al final sigue siendo peón")
    void shouldNotPromoteBeforeLastRank() {
        Position after = Position.initial().apply(new Move(Square.of("e2"), Square.of("e4")));
        assertThat(after.board().pieceAt(Square.of("e4"))).isEqualTo(Piece.WhitePawn);
    }

    @Test
    @DisplayName("El peón blanco puede coronar a caballo")
    void shouldPromoteWhitePawnToKnight() {
        Position position = new Position(new Board(Map.of(Square.of("a7"), Piece.WhitePawn)),
                new State(Color.White, Set.of()));
        Position after = position.apply(new Move(Square.of("a7"), Square.of("a8"), 'n'));
        assertThat(after.board().pieceAt(Square.of("a8"))).isEqualTo(Piece.WhiteKnight);
    }

    @Test
    @DisplayName("El peón negro puede coronar a torre")
    void shouldPromoteBlackPawnToRook() {
        Position position = new Position(new Board(Map.of(Square.of("h2"), Piece.BlackPawn)),
                new State(Color.Black, Set.of()));
        Position after = position.apply(new Move(Square.of("h2"), Square.of("h1"), 'r'));
        assertThat(after.board().pieceAt(Square.of("h1"))).isEqualTo(Piece.BlackRook);
    }
}
