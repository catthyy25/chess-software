package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.operations.RetrieveHistoryOperation;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

public class RetrieveHistoryOperationTest {
    private final MatchStore store = new InMemoryMatchStore();

    @Test
    @DisplayName("The history has the finished matches of the player, newest first")
    void shouldRetrieveFinishedMatches() {
        save(matchOf("ana", "leo", "111111").endedWith(new Result(Color.White, "checkmate"), "2026-12-27T10:00:00Z"));
        save(matchOf("eva", "ana", "222222").endedWith(new Result(null, "stalemate"), "2026-12-28T10:00:00Z"));
        save(matchOf("eva", "leo", "333333").endedWith(new Result(Color.Black, "resignation"), "2026-12-28T11:00:00Z"));
        save(matchOf("ana", "leo", "444444"));
        save(Match.createdBy("ana", Color.White, "555555"));
        assertThat(historyOf("ana")).containsSubsequence("222222", "stalemate", "111111", "checkmate")
                .doesNotContain("333333", "444444", "555555");
    }

    @Test
    @DisplayName("The history has 20 matches at most")
    void shouldLimitHistory() {
        IntStream.range(100000, 100025).mapToObj(code -> matchOf("ana", "leo", "" + code)
                .endedWith(new Result(Color.White, "checkmate"), "2026-12-28T10:00:00Z")).forEach(this::save);
        assertThat(historyOf("ana").split("\"code\"")).hasSize(21);
    }

    @Test
    @DisplayName("A player without matches has an empty history")
    void shouldRetrieveEmptyHistory() {
        assertThat(historyOf("ana")).isEqualTo("[]");
    }

    @Test
    @DisplayName("The history needs a player")
    void shouldRequirePlayer() {
        assertThat(retrieve(Map.of()).status()).isEqualTo(400);
        assertThat(retrieve(Map.of("playerId", " ")).status()).isEqualTo(400);
    }

    private Match matchOf(String white, String black, String code) {
        return Match.createdBy(white, Color.White, code).joinedBy(black, "game-" + code);
    }

    private void save(Match match) {
        store.save(match.code(), new JsonMatchSerializer().serialize(match));
    }

    private String historyOf(String player) {
        return new String(retrieve(Map.of("playerId", player)).result());
    }

    private UseCase.Output retrieve(Map<String, String> input) {
        return new RetrieveHistoryOperation(store, new JsonMatchDeserializer(), new JsonMatchSerializer()).execute(input::get);
    }
}
