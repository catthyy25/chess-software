package software.ulpgc.gameservice.architecture.usecases;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;
import software.ulpgc.gameservice.architecture.ports.deserialization.MoveDeserializer;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;

public class UpdateGameOperation implements UseCase {
    private final GameStore store;
    private final GameDeserializer gameDeserializer;
    private final GameSerializer gameSerializer;
    private final MoveDeserializer moveDeserializer;
    private final MoveValidator validator;

    public UpdateGameOperation(GameStore store, GameDeserializer gameDeserializer, GameSerializer gameSerializer, MoveDeserializer moveDeserializer, MoveValidator validator) {
        this.store = store;
        this.gameDeserializer = gameDeserializer;
        this.gameSerializer = gameSerializer;
        this.moveDeserializer = moveDeserializer;
        this.validator = validator;
    }

    @Override
    public Output execute(Input input) {
        if (!store.exists(input.get("id"))) return new Response(404, "Partida no encontrada".getBytes());
        try {
            return new Response(200, update(input).getBytes());
        } catch (MoveException e) {
            return new Response(400, e.getMessage().getBytes());
        }
    }

    private String update(Input input) throws MoveException {
        Game game = gameDeserializer.deserialize(store.load(input.get("id")));
        Move move = moveDeserializer.deserialize(input.get("move"));
        validator.validate(game.last(), move);
        Game updated = game.with(game.last().apply(move));
        String serialized = gameSerializer.serialize(updated);
        store.save(input.get("id"), serialized);
        return serialized;
    }

}
