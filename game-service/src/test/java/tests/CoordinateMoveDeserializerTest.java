package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.CoordinateMoveDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CoordinateMoveDeserializerTest {
    private CoordinateMoveDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new CoordinateMoveDeserializer();
    }

    @Test
    @DisplayName("Debe deserializar un movimiento en notación de coordenadas")
    void shouldDeserializeMove() throws MoveException {
        Move move = deserializer.deserialize("e2e4");
        assertThat(move.from()).isEqualTo(Square.of("e2"));
        assertThat(move.to()).isEqualTo(Square.of("e4"));
    }

    @Test
    @DisplayName("Debe deserializar un movimiento de caballo")
    void shouldDeserializeKnightMove() throws MoveException {
        Move move = deserializer.deserialize("g1f3");
        assertThat(move).isEqualTo(new Move(Square.of("g1"), Square.of("f3")));
    }

    @Test
    @DisplayName("Debe rechazar textos con longitud incorrecta")
    void shouldRejectWrongLength() {
        assertThatThrownBy(() -> deserializer.deserialize("e2"))
                .isInstanceOf(MoveException.class);
        assertThatThrownBy(() -> deserializer.deserialize("e2e4qq"))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Debe rechazar un texto vacío")
    void shouldRejectEmptyText() {
        assertThatThrownBy(() -> deserializer.deserialize(""))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Debe rechazar casillas que no existen")
    void shouldRejectInvalidSquares() {
        assertThatThrownBy(() -> deserializer.deserialize("z9z9"))
                .isInstanceOf(MoveException.class);
    }

    @Test
    @DisplayName("Debe leer la pieza elegida al coronar")
    void shouldDeserializePromotionChoice() throws MoveException {
        assertThat(deserializer.deserialize("e7e8n").promotion()).isEqualTo('n');
    }

    @Test
    @DisplayName("Sin letra de coronación se elige dama")
    void shouldDefaultPromotionToQueen() throws MoveException {
        assertThat(deserializer.deserialize("e7e8").promotion()).isEqualTo('q');
    }

    @Test
    @DisplayName("Debe rechazar una pieza de coronación que no existe")
    void shouldRejectInvalidPromotionChoice() {
        assertThatThrownBy(() -> deserializer.deserialize("e7e8k"))
                .isInstanceOf(MoveException.class);
    }

}