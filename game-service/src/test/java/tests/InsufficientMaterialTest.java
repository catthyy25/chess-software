package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.InsufficientMaterialDetector;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenBoardDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

public class InsufficientMaterialTest {
    private final InsufficientMaterialDetector detector = new InsufficientMaterialDetector();

    @Test
    @DisplayName("King against king is a draw")
    void shouldDetectOnlyKings() {
        assertThat(isInsufficient("8/8/8/8/8/6k1/8/4K3")).isTrue();
    }

    @Test
    @DisplayName("A single knight or bishop cannot give checkmate")
    void shouldDetectSingleMinorPiece() {
        assertThat(isInsufficient("8/8/8/8/8/8/8/n3K1k1")).isTrue();
        assertThat(isInsufficient("8/8/8/8/8/8/8/B3K1k1")).isTrue();
    }

    @Test
    @DisplayName("A pawn, a rook or a queen is enough to go on")
    void shouldAcceptPiecesThatCanWin() {
        assertThat(isInsufficient("8/8/8/8/8/p7/8/4K1k1")).isFalse();
        assertThat(isInsufficient("8/8/8/8/8/8/8/r3K1k1")).isFalse();
        assertThat(isInsufficient("8/8/8/8/8/8/8/q3K1k1")).isFalse();
    }

    @Test
    @DisplayName("Two minor pieces are enough to go on")
    void shouldAcceptTwoMinorPieces() {
        assertThat(isInsufficient("8/8/8/8/8/8/8/n1b1K1k1")).isFalse();
    }

    private boolean isInsufficient(String board) {
        return detector.isInsufficient(new FenBoardDeserializer().deserialize(board));
    }
}
