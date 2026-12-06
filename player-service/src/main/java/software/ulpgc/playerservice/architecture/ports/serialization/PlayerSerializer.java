package software.ulpgc.playerservice.architecture.ports.serialization;

import software.ulpgc.playerservice.architecture.model.Player;

public interface PlayerSerializer {
    String serialize(Player player);
}
