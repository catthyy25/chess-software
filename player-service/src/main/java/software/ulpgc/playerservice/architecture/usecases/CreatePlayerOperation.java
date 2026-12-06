package software.ulpgc.playerservice.architecture.usecases;

import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;

import java.util.UUID;

public class CreatePlayerOperation implements UseCase {
    private final PlayerStore store;
    private final PlayerSerializer serializer;

    public CreatePlayerOperation(PlayerStore store, PlayerSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        return isBlank(input.get("name"))
                ? new Response(400, "El nombre es obligatorio".getBytes())
                : new Response(201, create(input).getBytes());
    }

    private String create(Input input) {
        Player player = new Player(UUID.randomUUID().toString(),
                input.get("name"), input.get("avatar"), input.get("email"));
        String json = serializer.serialize(player);
        store.save(player.id(), json);
        return json;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
