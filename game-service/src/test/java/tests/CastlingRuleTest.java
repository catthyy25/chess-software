package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CastlingRuleTest {
    private static final Move SHORT = new Move(Square.of("e1"), Square.of("g1"));
    private static final Move LONG = new Move(Square.of("e1"), Square.of("c1"));
    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("Castling is allowed when none of the king's squares is attacked")
    void shouldAcceptSafeCastling() {
        assertAccepted(SHORT, "a8", Piece.BlackRook);
    }

    @Test
    @DisplayName("Castling is not allowed while the king is in check")
    void shouldRejectCastlingInCheck() {
        assertRejected(SHORT, "e8", Piece.BlackRook);
    }

    @Test
    @DisplayName("Kingside castling is not allowed when f1 is attacked")
    void shouldRejectShortCastlingThroughAttackedSquare() {
        assertRejected(SHORT, "f8", Piece.BlackRook);
    }

    @Test
    @DisplayName("Kingside castling is not allowed when a pawn attacks f1")
    void shouldRejectCastlingThroughSquareAttackedByPawn() {
        assertRejected(SHORT, "e2", Piece.BlackPawn);
    }

    @Test
    @DisplayName("Queenside castling is not allowed when d1 is attacked")
    void shouldRejectLongCastlingThroughAttackedSquare() {
        assertRejected(LONG, "d8", Piece.BlackRook);
    }

    @Test
    @DisplayName("Queenside castling is allowed even when b1 is attacked")
    void shouldAcceptLongCastlingWhenOnlyRookSquareIsAttacked() {
        assertAccepted(LONG, "b8", Piece.BlackRook);
    }

    private void assertAccepted(Move castling, String square, Piece attacker) {
        assertThatCode(() -> validator.validate(positionWith(square, attacker), castling))
                .doesNotThrowAnyException();
    }

    private void assertRejected(Move castling, String square, Piece attacker) {
        assertThatThrownBy(() -> validator.validate(positionWith(square, attacker), castling))
                .isInstanceOf(MoveException.class)
                .hasMessageStartingWith("Move not allowed");
    }

    private Position positionWith(String square, Piece attacker) {
        return new Position(new Board(Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("a1"), Piece.WhiteRook,
                Square.of("h1"), Piece.WhiteRook,
                Square.of(square), attacker)),
                new State(Color.White, Set.of(CastlingRight.values())));
    }
}
