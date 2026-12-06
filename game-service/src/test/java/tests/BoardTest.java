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
    @DisplayName("El camino está libre si no hay piezas entre origen y destino")
    void shouldBeClearWhenNoPiecesInBetween() {
        assertThat(board.isPathClear(Square.of("a2"), Square.of("a7"))).isTrue();
    }

    @Test
    @DisplayName("El camino está bloqueado si hay una pieza en medio")
    void shouldBeBlockedWhenPieceInBetween() {
        assertThat(board.isPathClear(Square.of("a1"), Square.of("a8"))).isFalse();
    }

    @Test
    @DisplayName("El camino a una casilla vecina siempre está libre")
    void shouldBeClearForAdjacentSquare() {
        assertThat(board.isPathClear(Square.of("e2"), Square.of("e3"))).isTrue();
    }

    @Test
    @DisplayName("El camino en diagonal se bloquea con un peón")
    void shouldBeBlockedDiagonally() {
        assertThat(board.isPathClear(Square.of("c1"), Square.of("h6"))).isFalse();
    }
}
