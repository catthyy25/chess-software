package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.GameGateway;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;

public class JoinMatchOperation implements UseCase {
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final MatchSerializer serializer;
    private final GameGateway games;

    public JoinMatchOperation(MatchStore store, MatchDeserializer deserializer, MatchSerializer serializer, GameGateway games) {
        this.store = store;
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.games = games;
    }

    @Override
    public Output execute(Input input) {
        String player = input.get("playerId");
        if (player == null || player.isBlank()) return new Response(400, "Player is required".getBytes());
        return store.exists(input.get("code"))
                ? join(deserializer.deserialize(store.load(input.get("code"))), player)
                : new Response(404, "Match not found".getBytes());
    }

    private Output join(Match match, String player) {
        if (match.has(player)) return new Response(409, "You are already in this match".getBytes());
        if (match.isFull()) return new Response(409, "This match is full".getBytes());
        String value = serializer.serialize(match.joinedBy(player, games.create()));
        store.save(match.code(), value);
        return new Response(200, value.getBytes());
    }
}
