package software.ulpgc.gameservice.architecture.ports.deserialization;

import software.ulpgc.gameservice.architecture.model.Move;

public interface MoveDeserializer {
    Move deserialize(String value);
}
