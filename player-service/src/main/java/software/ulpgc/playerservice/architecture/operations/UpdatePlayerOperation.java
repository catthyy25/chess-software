package software.ulpgc.playerservice.architecture.operations;

import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.ports.deserialization.PlayerDeserializer;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;

import java.util.Optional;

public class UpdatePlayerOperation implements UseCase {
    private final PlayerStore store;
    private final PlayerSerializer serializer;
    private final PlayerDeserializer deserializer;

    public UpdatePlayerOperation(PlayerStore store, PlayerSerializer serializer, PlayerDeserializer deserializer) {
        this.store = store;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? new Response(200, update(id, input).getBytes())
                : new Response(404, "Jugador no encontrado".getBytes());
    }

    private String update(String id, Input input) {
        Player old = deserializer.deserialize(store.load(id));
        Player updated = new Player(id,
                valueOr(input.get("name"), old.name()),
                valueOr(input.get("avatar"), old.avatar()),
                old.email());
        String json = serializer.serialize(updated);
        store.save(id, json);
        return json;
    }

    private String valueOr(String value, String before) {
        return Optional.ofNullable(value).filter(v -> !v.isBlank()).orElse(before);
    }
}
