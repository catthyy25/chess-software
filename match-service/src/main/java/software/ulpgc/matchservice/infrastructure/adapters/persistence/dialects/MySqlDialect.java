package software.ulpgc.matchservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.matchservice.infrastructure.adapters.persistence.SqlMatchStore;

public class MySqlDialect implements SqlMatchStore.SqlDialect {
    private static final String CREATE_MATCHES_TABLE = """
            CREATE TABLE IF NOT EXISTS matches (
                code VARCHAR(6) PRIMARY KEY,
                data JSON NOT NULL
            )
            """;
    private static final String SAVE_MATCH = """
            INSERT INTO matches (code, data)
            VALUES (?, ?) AS new
            ON DUPLICATE KEY UPDATE data = new.data
            """;

    @Override
    public String createMatchTable() {
        return CREATE_MATCHES_TABLE;
    }

    @Override
    public String load() {
        return "SELECT data FROM matches WHERE code = ?";
    }

    @Override
    public String loadAllOf() {
        return "SELECT data FROM matches WHERE ? IN (data->>'$.white', data->>'$.black')";
    }

    @Override
    public String save() {
        return SAVE_MATCH;
    }

    @Override
    public String delete() {
        return "DELETE FROM matches WHERE code = ?";
    }
}
