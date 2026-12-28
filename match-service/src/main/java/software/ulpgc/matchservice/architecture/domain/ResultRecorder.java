package software.ulpgc.matchservice.architecture.domain;

import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;

import java.time.Clock;

public class ResultRecorder {
    private final MatchStore store;
    private final MatchSerializer serializer;
    private final Clock clock;

    public ResultRecorder(MatchStore store, MatchSerializer serializer, Clock clock) {
        this.store = store;
        this.serializer = serializer;
        this.clock = clock;
    }

    public void record(Match match, Result result) {
        store.save(match.code(), serializer.serialize(match.endedWith(result, clock.instant().toString())));
    }
}
