package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;

import java.util.Comparator;
import java.util.List;

public class RetrieveHistoryOperation implements UseCase {
    private static final int LIMIT = 20;
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final MatchSerializer serializer;

    public RetrieveHistoryOperation(MatchStore store, MatchDeserializer deserializer, MatchSerializer serializer) {
        this.store = store;
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        String player = input.get("playerId");
        if (player == null || player.isBlank()) return new Response(400, "Player is required".getBytes());
        return new Response(200, serializer.serialize(historyOf(player)).getBytes());
    }

    private List<Match> historyOf(String player) {
        return store.loadAllOf(player).stream()
                .map(deserializer::deserialize)
                .filter(Match::isFinished)
                .sorted(Comparator.comparing(Match::endedAt).reversed())
                .limit(LIMIT)
                .toList();
    }
}
