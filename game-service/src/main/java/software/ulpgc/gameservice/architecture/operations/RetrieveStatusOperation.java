package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.StatusDetector;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;

public class RetrieveStatusOperation implements UseCase {
    private final GameStore store;
    private final GameDeserializer deserializer;
    private final StatusDetector status;

    public RetrieveStatusOperation(GameStore store, GameDeserializer deserializer, StatusDetector status) {
        this.store = store;
        this.deserializer = deserializer;
        this.status = status;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        if (!store.exists(id)) return new Response(404, "Game not found".getBytes());
        return new Response(200, status.statusOf(deserializer.deserialize(store.load(id))).getBytes());
    }
}
