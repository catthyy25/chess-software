package software.ulpgc.matchservice.architecture.domain;

import software.ulpgc.matchservice.architecture.model.Color;

import java.util.random.RandomGenerator;
import java.util.stream.Stream;

public class ColorChooser {
    private static final String RANDOM = "Random";
    private final RandomGenerator random;

    public ColorChooser(RandomGenerator random) {
        this.random = random;
    }

    public boolean accepts(String choice) {
        return Stream.of("White", "Black", RANDOM).anyMatch(option -> option.equals(choice));
    }

    public Color colorFor(String choice) {
        return choice.equals(RANDOM) ? randomColor() : Color.valueOf(choice);
    }

    private Color randomColor() {
        return random.nextBoolean() ? Color.White : Color.Black;
    }
}
