package software.ulpgc.playerservice.architecture.operations;

import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;

public class RetrievePlayerOperation implements UseCase {
    private final PlayerStore store;

    public RetrievePlayerOperation(PlayerStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? new Response(200, store.load(id).getBytes())
                : new Response(404, "Jugador no encontrado".getBytes());
    }
}
