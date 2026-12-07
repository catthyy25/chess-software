package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.ports.GameStore;

public class RetrieveGameOperation implements UseCase {
    private final GameStore store;

    public RetrieveGameOperation(GameStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? new Response(200, store.load(id).getBytes())
                : new Response(404, "Partida no encontrada".getBytes());
    }
}
