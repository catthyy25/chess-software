package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.ProfileEditor;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.deserialization.UserDeserializer;

public class DeleteUserOperation implements UseCase {
    private final UserStore store;
    private final UserDeserializer deserializer;
    private final ProfileEditor editor;

    public DeleteUserOperation(UserStore store, UserDeserializer deserializer, ProfileEditor editor) {
        this.store = store;
        this.deserializer = deserializer;
        this.editor = editor;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? delete(deserializer.deserialize(store.load(id)), input.get("password"))
                : new Response(404, "User not found".getBytes());
    }

    private Output delete(User user, String password) {
        if (!editor.isOwner(user, password)) return new Response(403, "Wrong password".getBytes());
        editor.anonymize(user);
        store.delete(user.id());
        return new Response(204, new byte[0]);
    }
}
