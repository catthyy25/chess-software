package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.infrastructure.adapters.persistence.SqlGameStore.SqlDialect;
import software.ulpgc.gameservice.infrastructure.adapters.persistence.dialects.MySqlDialect;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class MySqlDialectTest {

    @Test
    @DisplayName("Each kind of game uses only its own table")
    void shouldUseItsOwnTable() {
        assertThat(sentencesOf(new MySqlDialect("games"))).allMatch(sql -> sql.contains(" games "));
        assertThat(sentencesOf(new MySqlDialect("local_games"))).allMatch(sql -> sql.contains(" local_games "));
    }

    private Stream<String> sentencesOf(SqlDialect dialect) {
        return Stream.of(dialect.createGameTable(), dialect.load(), dialect.save());
    }
}
