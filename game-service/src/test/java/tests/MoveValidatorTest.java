package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator();
    private final Position position = new Position(Board.initial(),
            new State(Color.White, Set.of(CastlingRight.values())));

    @Test
    @DisplayName("A legal move does not throw an exception")
    void shouldAcceptLegalMove() {
        assertThatCode(() -> validator.validate(position, new Move(Square.of("e2"), Square.of("e4"))))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Moving from an empty square is not allowed")
    void shouldRejectEmptySquare() {
        assertThatThrownBy(() -> validator.validate(position, new Move(Square.of("c5"), Square.of("e5"))))
                .isInstanceOf(MoveException.class)
                .hasMessage("There is no piece on the origin square");
    }

    @Test
    @DisplayName("Black cannot move on White's turn")
    void shouldRejectWrongTurn() {
        assertThatThrownBy(() -> validator.validate(position, new Move(Square.of("e7"), Square.of("e5"))))
                .isInstanceOf(MoveException.class)
                .hasMessage("It is not your turn");
    }
}