package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.domain.CodeGenerator;
import software.ulpgc.matchservice.architecture.ports.MatchStore;

import java.util.Random;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class CodeGeneratorTest {
    private final MatchStore store = new InMemoryMatchStore();

    @Test
    @DisplayName("Codes always have six digits")
    void shouldGenerateSixDigits() {
        CodeGenerator codes = new CodeGenerator(store, new Random(1));
        assertThat(Stream.generate(codes::next).limit(1000)).allMatch(code -> code.matches("[1-9][0-9]{5}"));
    }

    @Test
    @DisplayName("A code that is already used is not repeated")
    void shouldSkipUsedCode() {
        String used = new CodeGenerator(store, new Random(1)).next();
        store.save(used, "{}");
        assertThat(new CodeGenerator(store, new Random(1)).next()).isNotEqualTo(used);
    }
}
