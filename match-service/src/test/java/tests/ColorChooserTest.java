package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.matchservice.architecture.domain.ColorChooser;
import software.ulpgc.matchservice.architecture.model.Color;

import java.util.Random;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class ColorChooserTest {
    private final ColorChooser colors = new ColorChooser(new Random(1));

    @Test
    @DisplayName("White and Black are respected")
    void shouldRespectChoice() {
        assertThat(colors.colorFor("White")).isEqualTo(Color.White);
        assertThat(colors.colorFor("Black")).isEqualTo(Color.Black);
    }

    @Test
    @DisplayName("Random can give both colors")
    void shouldGiveBothColors() {
        assertThat(Stream.generate(() -> colors.colorFor("Random")).limit(100)).contains(Color.White, Color.Black);
    }

    @Test
    @DisplayName("Any other choice is rejected")
    void shouldRejectUnknownChoice() {
        assertThat(Stream.of("White", "Black", "Random")).allMatch(colors::accepts);
        assertThat(Stream.of("white", "Green", "", null)).noneMatch(colors::accepts);
    }
}
