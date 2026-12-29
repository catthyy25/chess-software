package software.ulpgc.gameservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.gameservice.infrastructure.adapters.persistence.SqlGameStore;

public class MySqlDialect implements SqlGameStore.SqlDialect {
    private static final String CREATE_GAMES_TABLE = """
            CREATE TABLE IF NOT EXISTS %s (
                id VARCHAR(36) PRIMARY KEY,
                data MEDIUMTEXT NOT NULL
            )
            """;
    private static final String SAVE_GAME = """
            INSERT INTO %s (id, data)
            VALUES (?, ?) AS new
            ON DUPLICATE KEY UPDATE data = new.data
            """;
    private final String table;

    public MySqlDialect(String table) {
        this.table = table;
    }

    @Override
    public String createGameTable() {
        return CREATE_GAMES_TABLE.formatted(table);
    }

    @Override
    public String load() {
        return "SELECT data FROM %s WHERE id = ?".formatted(table);
    }

    @Override
    public String save() {
        return SAVE_GAME.formatted(table);
    }
}
