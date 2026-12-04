package software.ulpgc.gameservice.architecture.ports;

import software.ulpgc.gameservice.architecture.model.State;

public interface StateSerializer {
    String serialize(State state);
}
