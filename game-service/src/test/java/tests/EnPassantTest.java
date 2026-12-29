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
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EnPassantTest {
    private final MoveValidator validator = new MoveValidator();
    private final Position afterDoubleStep = new Position(
            new Board(Map.of(Square.of("e2"), Piece.WhitePawn, Square.of("d4"), Piece.BlackPawn)),
            new State(Color.White, Set.of(), Optional.empty()))
            .apply(new Move(Square.of("e2"), Square.of("e4")));

    @Test
    @DisplayName("The skipped square is recorded after a two-square advance")
    void shouldRememberSkippedSquare() {
        assertThat(afterDoubleStep.state().enPassant()).contains(Square.of("e3"));
    }

    @Test
    @DisplayName("A black pawn can capture en passant")
    void shouldAllowEnPassant() {
        assertThatCode(() -> validator.validate(afterDoubleStep, new Move(Square.of("d4"), Square.of("e3"))))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("The captured pawn is removed after an en passant capture")
    void shouldRemoveCapturedPawn() {
        Position after = afterDoubleStep.apply(new Move(Square.of("d4"), Square.of("e3")));
        assertThat(after.board().pieceAt(Square.of("e3"))).isEqualTo(Piece.BlackPawn);
        assertThat(after.board().isEmpty(Square.of("e4"))).isTrue();
    }

    @Test
    @DisplayName("En passant is rejected if the two-square advance was not the previous move")
    void shouldRejectLateEnPassant() {
        Position position = new Position(
                new Board(Map.of(Square.of("e4"), Piece.WhitePawn, Square.of("d4"), Piece.BlackPawn)),
                new State(Color.Black, Set.of(), Optional.empty()));
        assertThatThrownBy(() -> validator.validate(position, new Move(Square.of("d4"), Square.of("e3"))))
                .isInstanceOf(MoveException.class);
    }
}
