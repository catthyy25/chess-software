package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.domain.ResultRecorder;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.PlayMatchOperation;
import software.ulpgc.matchservice.architecture.operations.actions.MatchAction;
import software.ulpgc.matchservice.architecture.operations.actions.MoveAction;
import software.ulpgc.matchservice.architecture.operations.actions.ResignAction;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.util.Map;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

public class PlayMatchOperationTest {
    private final MatchStore store = new InMemoryMatchStore();
    private final SeatKeys keys = new SeatKeys(new InMemoryKeyStore());
    private final InMemoryGameGateway games = new InMemoryGameGateway();
    private final ResultRecorder recorder = new ResultRecorder(store, new JsonMatchSerializer(),
            Clock.fixed(Instant.parse("2026-12-28T10:00:00Z"), ZoneOffset.UTC));
    private final MatchAction move = new MoveAction(games);
    private final MatchAction resign = new ResignAction(games);

    @BeforeEach
    void saveMatches() {
        Match open = Match.createdBy("ana", Color.White, "111111");
        store.save("111111", new JsonMatchSerializer().serialize(open));
        store.save("222222", new JsonMatchSerializer().serialize(Match.createdBy("ana", Color.White, "222222").joinedBy("leo", "game-1")));
    }

    @Test
    @DisplayName("Each player moves with their own color")
    void shouldMoveWithOwnColor() {
        assertThat(play(move, "222222", "ana").status()).isEqualTo(200);
        assertThat(play(move, "222222", "leo").status()).isEqualTo(200);
        assertThat(games.received()).containsExactly("game-1 e2e4 White", "game-1 e2e4 Black");
    }

    @Test
    @DisplayName("Each player resigns with their own color")
    void shouldResignWithOwnColor() {
        play(resign, "222222", "leo");
        assertThat(games.received()).containsExactly("game-1 resign Black");
    }

    @Test
    @DisplayName("Other people cannot play")
    void shouldRejectStranger() {
        assertThat(play(move, "222222", "eva").status()).isEqualTo(403);
        assertThat(new PlayMatchOperation(store, new JsonMatchDeserializer(), resign, recorder, keys)
                .execute(Map.of("code", "222222")::get).status()).isEqualTo(403);
        assertThat(games.received()).isEmpty();
    }

    @Test
    @DisplayName("Nobody can play for another person without their key")
    void shouldRejectImpostor() {
        keys.give("222222", "ana");
        assertThat(new PlayMatchOperation(store, new JsonMatchDeserializer(), move, recorder, keys)
                .execute(Map.of("code", "222222", "playerId", "ana", "move", "e2e4", "key", "invented")::get).status()).isEqualTo(403);
        assertThat(games.received()).isEmpty();
    }

    @Test
    @DisplayName("Nobody can play until the friend joins")
    void shouldWaitForFriend() {
        assertThat(play(move, "111111", "ana").status()).isEqualTo(409);
        assertThat(games.received()).isEmpty();
    }

    @Test
    @DisplayName("An unknown match cannot be played")
    void shouldRejectUnknownMatch() {
        assertThat(play(move, "999999", "ana").status()).isEqualTo(404);
    }

    @Test
    @DisplayName("The player who gives checkmate wins")
    void shouldRecordCheckmate() {
        games.reach("checkmate");
        play(move, "222222", "leo");
        assertThat(saved().result()).isEqualTo(new Result(Color.Black, "checkmate"));
        assertThat(saved().endedAt()).isEqualTo("2026-12-28T10:00:00Z");
    }

    @Test
    @DisplayName("The rival of the player who resigns wins")
    void shouldRecordResignation() {
        play(resign, "222222", "leo");
        assertThat(saved().result()).isEqualTo(new Result(Color.White, "resignation"));
    }

    @Test
    @DisplayName("Nobody wins a draw")
    void shouldRecordDraw() {
        assertThat(savedAfterReaching("stalemate").result()).isEqualTo(new Result(null, "stalemate"));
        assertThat(savedAfterReaching("insufficient material").result()).isEqualTo(new Result(null, "insufficient material"));
    }

    @Test
    @DisplayName("There is no result while the game goes on")
    void shouldNotRecordUnfinishedGame() {
        assertThat(savedAfterReaching("playing").isFinished()).isFalse();
        assertThat(savedAfterReaching("check").isFinished()).isFalse();
    }

    @Test
    @DisplayName("A rejected action does not change the result")
    void shouldNotRecordRejectedAction() {
        games.reject();
        play(resign, "222222", "leo");
        assertThat(saved().isFinished()).isFalse();
    }

    private Match savedAfterReaching(String status) {
        games.reach(status);
        play(move, "222222", "ana");
        return saved();
    }

    private Match saved() {
        return new JsonMatchDeserializer().deserialize(store.load("222222"));
    }

    private UseCase.Output play(MatchAction action, String code, String player) {
        return new PlayMatchOperation(store, new JsonMatchDeserializer(), action, recorder, keys)
                .execute(Map.of("code", code, "playerId", player, "move", "e2e4", "key", keys.give(code, player))::get);
    }
}
