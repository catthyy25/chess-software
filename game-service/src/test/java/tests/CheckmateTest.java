package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.CheckmateDetector;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckmateTest {
    private final CheckmateDetector detector =
            new CheckmateDetector(new CheckDetector(new PieceRule()), new LegalMoveDetector(new MoveValidator()));

    @Test
    @DisplayName("Mate del pastor tonto: las blancas están en jaque mate")
    void shouldDetectFoolsMate() {
        Position position = Position.initial()
                .apply(move("f2", "f3"))
                .apply(move("e7", "e5"))
                .apply(move("g2", "g4"))
                .apply(move("d8", "h4"));
        assertThat(detector.isCheckmate(position)).isTrue();
    }

    @Test
    @DisplayName("La posición inicial no es jaque mate")
    void shouldNotDetectCheckmateAtStart() {
        assertThat(detector.isCheckmate(Position.initial())).isFalse();
    }

    @Test
    @DisplayName("Estar en jaque con salida no es jaque mate")
    void shouldNotDetectCheckmateWhenKingCanEscape() {
        Position position = Position.initial()
                .apply(move("e2", "e4"))
                .apply(move("f7", "f6"))
                .apply(move("d1", "h5"));
        assertThat(detector.isCheckmate(position)).isFalse();
    }

    private Move move(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }
}
