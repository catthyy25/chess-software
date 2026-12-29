package software.ulpgc.playerservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.playerservice.infrastructure.adapters.persistence.SqlPlayerStore;

public class MySqlDialect implements SqlPlayerStore.SqlDialect {
    private static final String CREATE_PLAYERS_TABLE = """
            CREATE TABLE IF NOT EXISTS players (
                id VARCHAR(36) PRIMARY KEY,
                data JSON NOT NULL
            )
            """;
    private static final String SAVE_PLAYER = """
            INSERT INTO players (id, data)
            VALUES (?, ?) AS new
            ON DUPLICATE KEY UPDATE data = new.data
            """;

    @Override
    public String createPlayerTable() {
        return CREATE_PLAYERS_TABLE;
    }

    @Override
    public String load() {
        return "SELECT data FROM players WHERE id = ?";
    }

    @Override
    public String save() {
        return SAVE_PLAYER;
    }
}
