package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.*;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.architecture.ports.serialization.PositionSerializer;
import software.ulpgc.gameservice.infrastructure.adapters.serialization.FenBoardSerializer;
import software.ulpgc.gameservice.infrastructure.adapters.serialization.FenPositionSerializer;
import software.ulpgc.gameservice.infrastructure.adapters.serialization.FenStateSerializer;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class FenPositionSerializerTest {
    private final PositionSerializer serializer = new FenPositionSerializer(new FenBoardSerializer(), new FenStateSerializer());
    private final Position initial = new Position(Board.initial(), new State(Color.White, Set.of(CastlingRight.values())));

    @Test
    @DisplayName("Debe serializar la posición inicial en FEN")
    void shouldSerializeInitialPosition() {
        assertThat(serializer.serialize(initial))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    @Test
    @DisplayName("Debe cambiar de turno después de mover")
    void shouldSerializeAfterMove() {
        Position position = initial.apply(new Move(Square.of("e2"), Square.of("e4")));
        assertThat(serializer.serialize(position))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
    }
}
