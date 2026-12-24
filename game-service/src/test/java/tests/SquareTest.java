package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

public class SquareTest {

    @Test
    @DisplayName("Should create the same square from text and from numbers")
    void shouldCreateSameSquareFromTextAndNumbers() {
        assertThat(Square.of("e4")).isEqualTo(Square.of(4, 3));
    }

    @Test
    @DisplayName("Should step one square vertically")
    void shouldStepVertically() {
        assertThat(Square.towards(Square.of("a1"), Square.of("a8"))).isEqualTo(Square.of("a2"));
    }

    @Test
    @DisplayName("Should step one square horizontally")
    void shouldStepHorizontally() {
        assertThat(Square.towards(Square.of("h5"), Square.of("c5"))).isEqualTo(Square.of("g5"));
    }

    @Test
    @DisplayName("Should step one square diagonally")
    void shouldStepDiagonally() {
        assertThat(Square.towards(Square.of("e4"), Square.of("b1"))).isEqualTo(Square.of("d3"));
    }

}
