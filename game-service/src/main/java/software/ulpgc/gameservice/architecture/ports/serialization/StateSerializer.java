package software.ulpgc.gameservice.architecture.ports.serialization;

import software.ulpgc.gameservice.architecture.model.State;

public interface StateSerializer {
    String serialize(State state);
}
