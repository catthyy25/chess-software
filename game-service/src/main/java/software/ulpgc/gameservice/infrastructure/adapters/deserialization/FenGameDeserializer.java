package software.ulpgc.gameservice.infrastructure.adapters.deserialization;

import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;
import software.ulpgc.gameservice.architecture.ports.deserialization.PositionDeserializer;

import java.util.Map;
import java.util.Optional;

public class FenGameDeserializer implements GameDeserializer {
    private static final Map<String, Color> RESIGNED = Map.of("0-1", Color.White, "1-0", Color.Black);
    private final PositionDeserializer positionDeserializer;

    public FenGameDeserializer(PositionDeserializer positionDeserializer) {
        this.positionDeserializer = positionDeserializer;
    }

    @Override
    public Game deserialize(String data) {
        return new Game(data.lines()
                .filter(line -> !line.isBlank() && !RESIGNED.containsKey(line))
                .map(positionDeserializer::deserialize)
                .toList(), resignedIn(data));
    }

    private Optional<Color> resignedIn(String data) {
        return data.lines().filter(RESIGNED::containsKey).map(RESIGNED::get).findFirst();
    }
}