package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.StatusDetector;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.observers.GameSaver;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;

public class ResignGameOperation implements UseCase {
    private final GameStore store;
    private final GameDeserializer deserializer;
    private final GameSerializer serializer;
    private final StatusDetector status;

    public ResignGameOperation(GameStore store, GameDeserializer deserializer, GameSerializer serializer, StatusDetector status) {
        this.store = store;
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.status = status;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        if (!store.exists(id)) return new Response(404, "Game not found".getBytes());
        Game game = deserializer.deserialize(store.load(id)).add(new GameSaver(id, store, serializer));
        if (status.isFinished(game)) return new Response(409, "Game is over".getBytes());
        return new Response(200, serializer.serialize(game.resign(loserIn(game, input.get("color")))).getBytes());
    }

    private Color loserIn(Game game, String color) {
        return color == null ? game.last().state().side() : Color.valueOf(color);
    }
}
