package software.ulpgc.matchservice.architecture.domain;

import software.ulpgc.matchservice.architecture.ports.MatchStore;

import java.util.random.RandomGenerator;

public class CodeGenerator {
    private static final int FIRST = 100_000;
    private static final int LIMIT = 1_000_000;
    private final MatchStore store;
    private final RandomGenerator random;

    public CodeGenerator(MatchStore store, RandomGenerator random) {
        this.store = store;
        this.random = random;
    }

    public String next() {
        return random.ints(FIRST, LIMIT)
                .mapToObj(String::valueOf)
                .filter(code -> !store.exists(code))
                .findFirst()
                .orElseThrow();
    }
}
