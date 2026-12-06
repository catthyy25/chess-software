package software.ulpgc.gameservice.infrastructure.adapters.serialization;

import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.ports.serialization.BoardSerializer;
import software.ulpgc.gameservice.architecture.ports.serialization.PositionSerializer;
import software.ulpgc.gameservice.architecture.ports.serialization.StateSerializer;

public class FenPositionSerializer implements PositionSerializer {
    private final BoardSerializer boardSerializer;
    private final StateSerializer stateSerializer;

    public FenPositionSerializer(BoardSerializer boardSerializer, StateSerializer stateSerializer) {
        this.boardSerializer = boardSerializer;
        this.stateSerializer = stateSerializer;
    }

    @Override
    public String serialize(Position position) {
        return boardSerializer.serialize(position.board()) + " " + stateSerializer.serialize(position.state()) + " - 0 1";
    }
}
