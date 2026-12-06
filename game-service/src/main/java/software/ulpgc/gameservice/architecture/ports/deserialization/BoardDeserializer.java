package software.ulpgc.gameservice.architecture.ports.deserialization;

import software.ulpgc.gameservice.architecture.model.Board;

public interface BoardDeserializer {
    Board deserialize(String value);
}
