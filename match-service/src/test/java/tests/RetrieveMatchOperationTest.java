package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.operations.RetrieveMatchOperation;
import software.ulpgc.matchservice.architecture.ports.MatchStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RetrieveMatchOperationTest {
    private final MatchStore store = new InMemoryMatchStore();

    @Test
    @DisplayName("A saved match can be consulted")
    void shouldRetrieveMatch() {
        store.save("111111", "{}");
        assertThat(retrieve("111111").status()).isEqualTo(200);
        assertThat(retrieve("111111").result()).isEqualTo("{}".getBytes());
    }

    @Test
    @DisplayName("An unknown code is not found")
    void shouldNotFindMatch() {
        assertThat(retrieve("999999").status()).isEqualTo(404);
    }

    private UseCase.Output retrieve(String code) {
        return new RetrieveMatchOperation(store).execute(Map.of("code", code)::get);
    }
}
