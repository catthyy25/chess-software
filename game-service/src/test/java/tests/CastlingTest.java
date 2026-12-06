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

public class CastlingTest {
    private final Position position = new Position(
            new Board(Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("h1"), Piece.WhiteRook)),
            new State(Color.White, Set.of(CastlingRight.values())));
    private final Position castled = position.apply(new Move(Square.of("e1"), Square.of("g1")));

    @Test
    @DisplayName("El rey llega a g1 al enrocar corto")
    void shouldMoveKing() {
        assertThat(castled.board().pieceAt(Square.of("g1"))).isEqualTo(Piece.WhiteKing);
    }

    @Test
    @DisplayName("La torre salta a f1 al enrocar corto")
    void shouldMoveRook() {
        assertThat(castled.board().pieceAt(Square.of("f1"))).isEqualTo(Piece.WhiteRook);
        assertThat(castled.board().isEmpty(Square.of("h1"))).isTrue();
    }

    @Test
    @DisplayName("Las blancas pierden sus derechos de enroque")
    void shouldLoseWhiteRights() {
        assertThat(castled.state().castlingRights())
                .containsExactlyInAnyOrder(CastlingRight.BLACK_KING_SIDE, CastlingRight.BLACK_QUEEN_SIDE);
    }
}