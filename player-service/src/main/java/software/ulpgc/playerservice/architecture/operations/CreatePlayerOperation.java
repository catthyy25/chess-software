package software.ulpgc.playerservice.architecture.operations;

import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;

import java.util.UUID;
import java.util.regex.Pattern;

public class CreatePlayerOperation implements UseCase {
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private final PlayerStore store;
    private final PlayerSerializer serializer;

    public CreatePlayerOperation(PlayerStore store, PlayerSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (isBlank(input.get("name"))) return new Response(400, "El nombre es obligatorio".getBytes());
        if (isInvalidEmail(input.get("email"))) return new Response(400, "El email no es válido".getBytes());
        return new Response(201, create(input).getBytes());
    }

    private boolean isInvalidEmail(String email) {
        return !isBlank(email) && !EMAIL.matcher(email).matches();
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
