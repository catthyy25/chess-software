package software.ulpgc.gameservice.architecture.ports.deserialization;

import software.ulpgc.gameservice.architecture.model.Position;

public interface PositionDeserializer {
    Position deserialize(String text);
}
