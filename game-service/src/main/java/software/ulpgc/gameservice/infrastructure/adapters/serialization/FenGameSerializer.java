package software.ulpgc.gameservice.infrastructure.adapters.serialization;

import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;
import software.ulpgc.gameservice.architecture.ports.serialization.PositionSerializer;

import java.util.stream.Collectors;

public class FenGameSerializer implements GameSerializer {
    private final PositionSerializer positionSerializer;

    public FenGameSerializer(PositionSerializer positionSerializer) {
        this.positionSerializer = positionSerializer;
    }

    @Override
    public String serialize(Game game) {
        return game.stream()
                .map(positionSerializer::serialize)
                .collect(Collectors.joining("\n"));
    }
}
