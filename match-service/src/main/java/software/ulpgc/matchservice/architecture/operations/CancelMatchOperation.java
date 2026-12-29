package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;

public class CancelMatchOperation implements UseCase {
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final SeatKeys keys;

    public CancelMatchOperation(MatchStore store, MatchDeserializer deserializer, SeatKeys keys) {
        this.store = store;
        this.deserializer = deserializer;
        this.keys = keys;
    }

    @Override
    public Output execute(Input input) {
        String code = input.get("code");
        return store.exists(code)
                ? cancel(deserializer.deserialize(store.load(code)), input)
                : new Response(404, "Match not found".getBytes());
    }

    private Output cancel(Match match, Input input) {
        if (!keys.open(match, input.get("playerId"), input.get("key"))) return new Response(403, "You are not in this match".getBytes());
        if (match.isFull()) return new Response(409, "The game has already started".getBytes());
        store.delete(match.code());
        return new Response(204, new byte[0]);
    }
}
