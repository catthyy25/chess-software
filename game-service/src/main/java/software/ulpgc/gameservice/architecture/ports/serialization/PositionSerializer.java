package software.ulpgc.gameservice.architecture.ports.serialization;

import software.ulpgc.gameservice.architecture.model.Position;

public interface PositionSerializer {
    String serialize(Position position);
}
