package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.domain.StalemateDetector;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenBoardDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenPositionDeserializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.FenStateDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

public class StalemateTest {
    private final StalemateDetector detector =
            new StalemateDetector(new CheckDetector(new PieceRule()), new LegalMoveDetector(new MoveValidator()));
    private final FenPositionDeserializer fen =
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());

    @Test
    @DisplayName("Black king on a8, not in check and with no moves: stalemate")
    void shouldDetectStalemate() {
        Position position = fen.deserialize("k7/8/1Q6/8/8/8/8/7K b - - 0 1");
        assertThat(detector.isStalemate(position)).isTrue();
    }

    @Test
    @DisplayName("The initial position is not stalemate")
    void shouldNotDetectStalemateAtStart() {
        assertThat(detector.isStalemate(Position.initial())).isFalse();
    }

    @Test
    @DisplayName("A checkmate is not a stalemate")
    void shouldNotDetectStalemateOnCheckmate() {
        Position position = Position.initial()
                .apply(move("f2", "f3"))
                .apply(move("e7", "e5"))
                .apply(move("g2", "g4"))
                .apply(move("d8", "h4"));
        assertThat(detector.isStalemate(position)).isFalse();
    }

    private Move move(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }
}
