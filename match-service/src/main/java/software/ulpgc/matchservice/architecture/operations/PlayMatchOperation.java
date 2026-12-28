package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.domain.ResultRecorder;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.actions.MatchAction;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;

public class PlayMatchOperation implements UseCase {
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final MatchAction action;
    private final ResultRecorder recorder;

    public PlayMatchOperation(MatchStore store, MatchDeserializer deserializer, MatchAction action, ResultRecorder recorder) {
        this.store = store;
        this.deserializer = deserializer;
        this.action = action;
        this.recorder = recorder;
    }

    @Override
    public Output execute(Input input) {
        String code = input.get("code");
        return store.exists(code)
                ? play(deserializer.deserialize(store.load(code)), input)
                : new Response(404, "Match not found".getBytes());
    }

    private Output play(Match match, Input input) {
        String player = input.get("playerId");
        if (player == null || !match.has(player)) return new Response(403, "You are not in this match".getBytes());
        if (!match.isFull()) return new Response(409, "Your friend has not joined yet".getBytes());
        Output output = action.execute(match, input);
        if (output.status() == 200) recordEnd(match, player);
        return output;
    }

    private void recordEnd(Match match, String player) {
        action.resultOf(match, match.colorOf(player)).ifPresent(result -> recorder.record(match, result));
    }
}
