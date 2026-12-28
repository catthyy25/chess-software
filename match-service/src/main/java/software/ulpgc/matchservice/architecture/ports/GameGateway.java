package software.ulpgc.matchservice.architecture.ports;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Color;

public interface GameGateway {
    String create();
    String status(String gameId);
    UseCase.Output move(String gameId, String move, Color color);
    UseCase.Output resign(String gameId, Color color);
}
