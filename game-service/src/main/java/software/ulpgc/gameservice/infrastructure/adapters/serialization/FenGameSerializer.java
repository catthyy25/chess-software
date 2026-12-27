package software.ulpgc.gameservice.infrastructure.adapters.serialization;

import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;
import software.ulpgc.gameservice.architecture.ports.serialization.PositionSerializer;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FenGameSerializer implements GameSerializer {
    private final PositionSerializer positionSerializer;

    public FenGameSerializer(PositionSerializer positionSerializer) {
        this.positionSerializer = positionSerializer;
    }

    @Override
    public String serialize(Game game) {
        return Stream.concat(game.stream().map(positionSerializer::serialize), game.resigned().map(this::resultOf).stream())
                .collect(Collectors.joining("\n"));
    }

    private String resultOf(Color resigned) {
        return resigned == Color.White ? "0-1" : "1-0";
    }
}
