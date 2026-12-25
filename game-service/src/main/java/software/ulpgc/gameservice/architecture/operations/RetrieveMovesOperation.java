package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;

import java.util.stream.Collectors;

public class RetrieveMovesOperation implements UseCase {
    private final GameStore store;
    private final GameDeserializer deserializer;
    private final LegalMoveDetector legalMoves;

    public RetrieveMovesOperation(GameStore store, GameDeserializer deserializer, LegalMoveDetector legalMoves) {
        this.store = store;
        this.deserializer = deserializer;
        this.legalMoves = legalMoves;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        if (!store.exists(id)) return new Response(404, "Game not found".getBytes());
        return new Response(200, movesIn(deserializer.deserialize(store.load(id)).last()).getBytes());
    }

    private String movesIn(Position position) {
        return legalMoves.legalMovesIn(position)
                .map(this::coordinatesOf)
                .collect(Collectors.joining("\n"));
    }

    private String coordinatesOf(Move move) {
        return move.from().name() + move.to().name();
    }
}
