package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.StatusDetector;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.observers.GameSaver;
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
    private final StatusDetector status;

    public UpdateGameOperation(GameStore store, GameDeserializer gameDeserializer, GameSerializer gameSerializer, MoveDeserializer moveDeserializer, MoveValidator validator, StatusDetector status) {
        this.store = store;
        this.gameDeserializer = gameDeserializer;
        this.gameSerializer = gameSerializer;
        this.moveDeserializer = moveDeserializer;
        this.validator = validator;
        this.status = status;
    }

    @Override
    public Output execute(Input input) {
        if (!store.exists(input.get("id"))) return new Response(404, "Game not found".getBytes());
        try {
            return new Response(200, update(input).getBytes());
        } catch (MoveException e) {
            return new Response(400, e.getMessage().getBytes());
        }
    }

    private String update(Input input) throws MoveException {
        Game game = load(input.get("id"));
        if (status.isFinished(game)) throw new MoveException("Game is over");
        if (!isTurnOf(input.get("color"), game)) throw new MoveException("It is not your turn");
        Move move = moveDeserializer.deserialize(input.get("move"));
        validator.validate(game.last(), move);
        return gameSerializer.serialize(game.with(game.last().apply(move)));
    }

    private Game load(String id) {
        return gameDeserializer.deserialize(store.load(id)).add(new GameSaver(id, store, gameSerializer));
    }

    private boolean isTurnOf(String color, Game game) {
        return color == null || color.equals(game.last().state().side().name());
    }
}
