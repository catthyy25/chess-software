package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.pieces.KnightRule;
import software.ulpgc.gameservice.architecture.domain.pieces.Rule;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

public class KnightRuleTest {
    private final Rule rule = new KnightRule();
    private final Board board = Board.initial();

    @Test
    @DisplayName("The knight can move in an L shape")
    void shouldAllowLShapedMove() {
        assertThat(rule.allows(board, new Move(Square.of("g1"), Square.of("f3")))).isTrue();
    }

    @Test
    @DisplayName("The knight cannot move in a straight line")
    void shouldNotAllowStraightMove() {
        assertThat(rule.allows(board, new Move(Square.of("g1"), Square.of("g2")))).isFalse();
    }
}
