package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.CheckmateDetector;
import software.ulpgc.gameservice.architecture.domain.StalemateDetector;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;

public class RetrieveStatusOperation implements UseCase {
    private final GameStore store;
    private final GameDeserializer deserializer;
    private final CheckDetector check;
    private final CheckmateDetector checkmate;
    private final StalemateDetector stalemate;

    public RetrieveStatusOperation(GameStore store, GameDeserializer deserializer, CheckDetector check, CheckmateDetector checkmate, StalemateDetector stalemate) {
        this.store = store;
        this.deserializer = deserializer;
        this.check = check;
        this.checkmate = checkmate;
        this.stalemate = stalemate;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        if (!store.exists(id)) return new Response(404, "Partida no encontrada".getBytes());
        Position position = deserializer.deserialize(store.load(id)).last();
        return new Response(200, statusOf(position).getBytes());
    }

    private String statusOf(Position position) {
        if (checkmate.isCheckmate(position)) return "checkmate";
        if (stalemate.isStalemate(position)) return "stalemate";
        if (check.isInCheck(position.board(), position.state().side())) return "check";
        return "playing";
    }
}
