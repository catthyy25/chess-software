package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.PresenceMonitor;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;

public class CheckPresenceOperation implements UseCase {
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final SeatKeys keys;
    private final PresenceMonitor presence;

    public CheckPresenceOperation(MatchStore store, MatchDeserializer deserializer, SeatKeys keys, PresenceMonitor presence) {
        this.store = store;
        this.deserializer = deserializer;
        this.keys = keys;
        this.presence = presence;
    }

    @Override
    public Output execute(Input input) {
        String code = input.get("code");
        return store.exists(code)
                ? check(deserializer.deserialize(store.load(code)), input)
                : new Response(404, "Match not found".getBytes());
    }

    private Output check(Match match, Input input) {
        String player = input.get("playerId");
        if (!keys.open(match, player, input.get("key"))) return new Response(403, "You are not in this match".getBytes());
        if (!match.isFull()) return new Response(409, "Your friend has not joined yet".getBytes());
        presence.greet(match, player);
        return new Response(200, (presence.isConnected(match, match.rivalOf(player)) ? "connected" : "disconnected").getBytes());
    }
}
