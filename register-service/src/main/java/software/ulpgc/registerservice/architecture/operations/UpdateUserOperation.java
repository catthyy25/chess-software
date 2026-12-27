package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.ProfileEditor;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.deserialization.UserDeserializer;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;

import java.util.Optional;

public class UpdateUserOperation implements UseCase {
    private final UserStore store;
    private final UserDeserializer deserializer;
    private final UserSerializer storeSerializer;
    private final UserSerializer responseSerializer;
    private final UserValidator validator;
    private final ProfileEditor editor;

    public UpdateUserOperation(UserStore store, UserDeserializer deserializer, UserSerializer storeSerializer,
                               UserSerializer responseSerializer, UserValidator validator, ProfileEditor editor) {
        this.store = store;
        this.deserializer = deserializer;
        this.storeSerializer = storeSerializer;
        this.responseSerializer = responseSerializer;
        this.validator = validator;
        this.editor = editor;
    }

    @Override
    public Output execute(Input input) {
        if (!store.exists(input.get("id"))) return new Response(404, "User not found".getBytes());
        User user = deserializer.deserialize(store.load(input.get("id")));
        if (!editor.isOwner(user, input.get("password"))) return new Response(403, "Wrong password".getBytes());
        Optional<String> error = validator.profileErrorIn(input);
        if (error.isPresent()) return new Response(400, error.get().getBytes());
        return conflictIn(user, input)
                .map(conflict -> new Response(409, conflict.getBytes()))
                .orElseGet(() -> new Response(200, update(user, input).getBytes()));
    }

    private Optional<String> conflictIn(User user, Input input) {
        if (!user.username().equalsIgnoreCase(input.get("username")) && store.existsUsername(input.get("username")))
            return Optional.of("Username already exists");
        return !user.email().equalsIgnoreCase(input.get("email")) && store.existsEmail(input.get("email"))
                ? Optional.of("Email already exists")
                : Optional.empty();
    }

    private String update(User user, Input input) {
        User edited = editor.edited(user, input);
        store.save(edited.id(), storeSerializer.serialize(edited));
        return responseSerializer.serialize(edited);
    }
}
