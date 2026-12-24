package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

public class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = Board.initial();
    }

    @Test
    @DisplayName("The path is clear when there are no pieces between origin and destination")
    void shouldBeClearWhenNoPiecesInBetween() {
        assertThat(board.isPathClear(Square.of("a2"), Square.of("a7"))).isTrue();
    }

    @Test
    @DisplayName("The path is blocked when there is a piece in between")
    void shouldBeBlockedWhenPieceInBetween() {
        assertThat(board.isPathClear(Square.of("a1"), Square.of("a8"))).isFalse();
    }

    @Test
    @DisplayName("The path to an adjacent square is always clear")
    void shouldBeClearForAdjacentSquare() {
        assertThat(board.isPathClear(Square.of("e2"), Square.of("e3"))).isTrue();
    }

    @Test
    @DisplayName("A pawn blocks a diagonal path")
    void shouldBeBlockedDiagonally() {
        assertThat(board.isPathClear(Square.of("c1"), Square.of("h6"))).isFalse();
    }
}
