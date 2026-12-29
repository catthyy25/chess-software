package software.ulpgc.matchservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.matchservice.infrastructure.adapters.persistence.SqlKeyStore;

public class MySqlKeyDialect implements SqlKeyStore.SqlDialect {
    private static final String CREATE_KEYS_TABLE = """
            CREATE TABLE IF NOT EXISTS seat_keys (
                code VARCHAR(6),
                player VARCHAR(36),
                seat_key VARCHAR(36) NOT NULL,
                PRIMARY KEY (code, player)
            )
            """;
    private static final String SAVE_KEY = """
            INSERT INTO seat_keys (code, player, seat_key)
            VALUES (?, ?, ?) AS new
            ON DUPLICATE KEY UPDATE seat_key = new.seat_key
            """;

    @Override
    public String createKeyTable() {
        return CREATE_KEYS_TABLE;
    }

    @Override
    public String saveKey() {
        return SAVE_KEY;
    }

    @Override
    public String existsKey() {
        return "SELECT 1 FROM seat_keys WHERE code = ? AND player = ? AND seat_key = ?";
    }
}
