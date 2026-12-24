package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.deserialization.UserDeserializer;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;

public class RetrieveUserOperation implements UseCase {
    private final UserStore store;
    private final UserDeserializer deserializer;
    private final UserSerializer responseSerializer;

    public RetrieveUserOperation(UserStore store, UserDeserializer deserializer, UserSerializer responseSerializer) {
        this.store = store;
        this.deserializer = deserializer;
        this.responseSerializer = responseSerializer;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? new Response(200, responseFor(id).getBytes())
                : new Response(404, "User not found".getBytes());
    }

    private String responseFor(String id) {
        return responseSerializer.serialize(deserializer.deserialize(store.load(id)));
    }
}
