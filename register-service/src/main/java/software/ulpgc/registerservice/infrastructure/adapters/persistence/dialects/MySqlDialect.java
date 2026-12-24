package software.ulpgc.registerservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.registerservice.infrastructure.adapters.persistence.SqlUserStore;

public class MySqlDialect implements SqlUserStore.SqlDialect {
    private static final String CREATE_USERS_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                id VARCHAR(36) PRIMARY KEY,
                data JSON NOT NULL,
                username VARCHAR(20) AS (data->>'$.username') STORED UNIQUE
            )
            """;
    private static final String SAVE_USER = """
            INSERT INTO users (id, data)
            VALUES (?, ?) AS new
            ON DUPLICATE KEY UPDATE data = new.data
            """;

    @Override
    public String createUserTable() {
        return CREATE_USERS_TABLE;
    }

    @Override
    public String load() {
        return "SELECT data FROM users WHERE id = ?";
    }

    @Override
    public String save() {
        return SAVE_USER;
    }

    @Override
    public String exists() {
        return "SELECT 1 FROM users WHERE id = ?";
    }

    @Override
    public String existsUsername() {
        return "SELECT 1 FROM users WHERE username = ?";
    }

    @Override
    public String existsEmail() {
        return "SELECT 1 FROM users WHERE LOWER(data ->> '$.email') = LOWER(?)";
    }
}
