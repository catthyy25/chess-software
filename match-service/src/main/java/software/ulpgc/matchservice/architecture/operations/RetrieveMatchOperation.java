package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.ports.MatchStore;

public class RetrieveMatchOperation implements UseCase {
    private final MatchStore store;

    public RetrieveMatchOperation(MatchStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        String code = input.get("code");
        return store.exists(code)
                ? new Response(200, store.load(code).getBytes())
                : new Response(404, "Match not found".getBytes());
    }
}
