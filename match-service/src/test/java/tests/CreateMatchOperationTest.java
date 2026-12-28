package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.CodeGenerator;
import software.ulpgc.matchservice.architecture.domain.ColorChooser;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.operations.CreateMatchOperation;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.util.Map;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateMatchOperationTest {
    private final MatchStore store = new InMemoryMatchStore();
    private final Random random = new Random(1);

    @Test
    @DisplayName("The creator gets the chosen color and waits for a friend")
    void shouldCreateMatch() {
        Match white = matchIn(create(Map.of("playerId", "ana", "color", "White")));
        Match black = matchIn(create(Map.of("playerId", "ana", "color", "Black")));
        assertThat(white).isEqualTo(new Match(white.code(), "ana", null, null, null, null));
        assertThat(black).isEqualTo(new Match(black.code(), null, "ana", null, null, null));
        assertThat(white.isFull()).isFalse();
    }

    @Test
    @DisplayName("The match is saved with its code")
    void shouldSaveMatch() {
        UseCase.Output output = create(Map.of("playerId", "ana", "color", "Random"));
        assertThat(output.status()).isEqualTo(201);
        assertThat(store.load(matchIn(output).code())).isEqualTo(new String(output.result()));
    }

    @Test
    @DisplayName("A match needs a player and a valid color")
    void shouldRejectInvalidData() {
        assertThat(create(Map.of("color", "White")).status()).isEqualTo(400);
        assertThat(create(Map.of("playerId", " ", "color", "White")).status()).isEqualTo(400);
        assertThat(create(Map.of("playerId", "ana")).status()).isEqualTo(400);
        assertThat(create(Map.of("playerId", "ana", "color", "Green")).status()).isEqualTo(400);
    }

    private UseCase.Output create(Map<String, String> input) {
        return new CreateMatchOperation(store, new JsonMatchSerializer(),
                new CodeGenerator(store, random), new ColorChooser(random)).execute(input::get);
    }

    private Match matchIn(UseCase.Output output) {
        return new JsonMatchDeserializer().deserialize(new String(output.result()));
    }
}
