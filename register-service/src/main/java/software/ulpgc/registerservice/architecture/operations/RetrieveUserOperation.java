package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.ports.UserStore;

public class RetrieveUserOperation implements UseCase {
    private final UserStore store;

    public RetrieveUserOperation(UserStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        String id = input.get("id");
        return store.exists(id)
                ? new Response(200, store.load(id).getBytes())
                : new Response(404, "Usuario no encontrado".getBytes());
    }
}