package software.ulpgc.gameservice.infrastructure.adapters.deserialization;

import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.ports.deserialization.BoardDeserializer;
import software.ulpgc.gameservice.architecture.ports.deserialization.PositionDeserializer;
import software.ulpgc.gameservice.architecture.ports.deserialization.StateDeserializer;

public class FenPositionDeserializer implements PositionDeserializer {
    private final BoardDeserializer boardDeserializer;
    private final StateDeserializer stateDeserializer;

    public FenPositionDeserializer(BoardDeserializer boardDeserializer, StateDeserializer stateDeserializer) {
        this.boardDeserializer = boardDeserializer;
        this.stateDeserializer = stateDeserializer;
    }

    @Override
    public Position deserialize(String value) {
        return new Position(boardDeserializer.deserialize(value), stateDeserializer.deserialize(value));
    }
}