package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenBoardDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenPositionDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenStateDeserializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class LegalMovesTest {
    private final LegalMoveDetector detector = new LegalMoveDetector(new MoveValidator());
    private final FenPositionDeserializer fen =
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());

    @Test
    @DisplayName("White has 20 legal moves at the start")
    void shouldFindInitialMoves() {
        assertThat(movesIn("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"))
                .hasSize(20)
                .contains("e2e3", "e2e4", "g1f3");
    }

    @Test
    @DisplayName("In check, another piece can block or capture the attacker")
    void shouldAllowBlockingAndCapturing() {
        assertThat(movesIn("4r1k1/8/8/1B6/8/8/3P1P2/4K3 w - - 0 1"))
                .containsExactlyInAnyOrder("b5e2", "b5e8", "e1d1", "e1f1");
    }

    @Test
    @DisplayName("In double check, only the king can move")
    void shouldOnlyMoveTheKingInDoubleCheck() {
        assertThat(movesIn("4r1k1/8/8/8/8/3n4/8/Q3K3 w - - 0 1"))
                .isNotEmpty()
                .allMatch(move -> move.startsWith("e1"));
    }

    @Test
    @DisplayName("There are no legal moves in checkmate")
    void shouldFindNoMovesInCheckmate() {
        assertThat(movesIn("6k1/8/8/8/8/8/5PPP/4r1K1 w - - 0 1")).isEmpty();
    }

    private List<String> movesIn(String position) {
        return detector.legalMovesIn(fen.deserialize(position))
                .map(move -> move.from().name() + move.to().name())
                .toList();
    }
}
