package software.ulpgc.playerservice.architecture.operations;

import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;

import java.util.UUID;

public class CreateGuestOperation implements UseCase {
    private final PlayerStore store;
    private final PlayerSerializer serializer;

    public CreateGuestOperation(PlayerStore store, PlayerSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        String id = UUID.randomUUID().toString();
        Player guest = new Player(id, "Invitado-" + id.substring(0, 4), "default.png", "");
        String json = serializer.serialize(guest);
        store.save(id, json);
        return new Response(201, json.getBytes());
    }
}
