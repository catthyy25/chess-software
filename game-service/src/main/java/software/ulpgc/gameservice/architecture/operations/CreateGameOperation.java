package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;

import java.util.List;
import java.util.UUID;

public class CreateGameOperation implements UseCase {
    private final GameStore store;
    private final GameSerializer gameSerializer;

    public CreateGameOperation(GameStore store, GameSerializer gameSerializer) {
        this.store = store;
        this.gameSerializer = gameSerializer;
    }

    @Override
    public Output execute(Input input) {
        String id = UUID.randomUUID().toString();
        store.save(id, gameSerializer.serialize(new Game(List.of(Position.initial()))));
        return new Response(201, id.getBytes());
    }
}