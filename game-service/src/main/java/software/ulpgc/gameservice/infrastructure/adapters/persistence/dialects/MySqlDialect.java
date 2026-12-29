package software.ulpgc.gameservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.gameservice.infrastructure.adapters.persistence.SqlGameStore;

public class MySqlDialect implements SqlGameStore.SqlDialect {
    private static final String CREATE_GAMES_TABLE = """
            CREATE TABLE IF NOT EXISTS games (
                id VARCHAR(36) PRIMARY KEY,
                data MEDIUMTEXT NOT NULL
            )
            """;
    private static final String SAVE_GAME = """
            INSERT INTO games (id, data)
            VALUES (?, ?) AS new
            ON DUPLICATE KEY UPDATE data = new.data
            """;

    @Override
    public String createGameTable() {
        return CREATE_GAMES_TABLE;
    }

    @Override
    public String load() {
        return "SELECT data FROM games WHERE id = ?";
    }

    @Override
    public String save() {
        return SAVE_GAME;
    }
}
