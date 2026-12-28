package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.StatusDetector;
import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.operations.ResignGameOperation;
import software.ulpgc.gameservice.architecture.operations.RetrieveStatusOperation;
import software.ulpgc.gameservice.architecture.operations.UpdateGameOperation;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.*;
import software.ulpgc.gameservice.infrastructure.adapters.serialization.*;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ResignationTest {
    private static final String WHITE_TO_MOVE = "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1";
    private static final String BLACK_TO_MOVE = "4k3/8/8/8/8/8/4P3/4K3 b - - 0 1";
    private static final String ONLY_KINGS = "4k3/8/8/8/8/8/8/4K3 w - - 0 1";
    private final GameStore store = new InMemoryGameStore();
    private final GameSerializer serializer = new FenGameSerializer(
            new FenPositionSerializer(new FenBoardSerializer(), new FenStateSerializer()));
    private final GameDeserializer deserializer = new FenGameDeserializer(
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
    private final StatusDetector status = new StatusDetector(
            new CheckDetector(new PieceRule()), new LegalMoveDetector(new MoveValidator()));
    private final UseCase resign = new ResignGameOperation(store, deserializer, serializer, status);

    @BeforeEach
    void saveGame() {
        store.save("game", WHITE_TO_MOVE);
    }

    @Test
    @DisplayName("When White resigns the game is saved as a Black win")
    void shouldSaveBlackWin() {
        assertThat(resign.execute(inputWith("game")).status()).isEqualTo(200);
        assertThat(store.load("game")).isEqualTo(WHITE_TO_MOVE + "\n0-1");
    }

    @Test
    @DisplayName("When Black resigns the game is saved as a White win")
    void shouldSaveWhiteWin() {
        store.save("game", BLACK_TO_MOVE);
        resign.execute(inputWith("game"));
        assertThat(store.load("game")).isEqualTo(BLACK_TO_MOVE + "\n1-0");
    }

    @Test
    @DisplayName("A player can resign during the turn of the other")
    void shouldResignWithGivenColor() {
        resign.execute(Map.of("id", "game", "color", "Black")::get);
        assertThat(store.load("game")).isEqualTo(WHITE_TO_MOVE + "\n1-0");
    }

    @Test
    @DisplayName("Only the color that has the turn can move")
    void shouldRejectMoveOutOfTurn() {
        UseCase.Output black = moveWith(Map.of("id", "game", "move", "e2e4", "color", "Black"));
        assertThat(black.status()).isEqualTo(400);
        assertThat(new String(black.result())).isEqualTo("It is not your turn");
        assertThat(moveWith(Map.of("id", "game", "move", "e2e4", "color", "White")).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("The status of a resigned game is resignation")
    void shouldReportResignation() {
        resign.execute(inputWith("game"));
        UseCase.Output output = new RetrieveStatusOperation(store, deserializer, status).execute(inputWith("game"));
        assertThat(new String(output.result())).isEqualTo("resignation");
    }

    @Test
    @DisplayName("Nobody can move after a resignation")
    void shouldRejectMoveAfterResignation() {
        resign.execute(inputWith("game"));
        UseCase.Output output = moveWith(Map.of("id", "game", "move", "e2e4"));
        assertThat(output.status()).isEqualTo(400);
        assertThat(new String(output.result())).isEqualTo("Game is over");
    }

    @Test
    @DisplayName("A finished game cannot be resigned")
    void shouldRejectResigningFinishedGame() {
        store.save("game", ONLY_KINGS);
        assertThat(resign.execute(inputWith("game")).status()).isEqualTo(409);
        assertThat(store.load("game")).isEqualTo(ONLY_KINGS);
    }

    @Test
    @DisplayName("An unknown game cannot be resigned")
    void shouldRejectUnknownGame() {
        assertThat(resign.execute(inputWith("other")).status()).isEqualTo(404);
    }

    private UseCase.Output moveWith(Map<String, String> input) {
        return new UpdateGameOperation(store, deserializer, serializer,
                new CoordinateMoveDeserializer(), new MoveValidator(), status).execute(input::get);
    }

    private static UseCase.Input inputWith(String id) {
        return Map.of("id", id, "move", "e2e4")::get;
    }

    private static class InMemoryGameStore implements GameStore {
        private final Map<String, String> games = new HashMap<>();

        @Override
        public String load(String id) {
            return games.get(id);
        }

        @Override
        public void save(String id, String game) {
            games.put(id, game);
        }

        @Override
        public boolean exists(String id) {
            return games.containsKey(id);
        }
    }
}
