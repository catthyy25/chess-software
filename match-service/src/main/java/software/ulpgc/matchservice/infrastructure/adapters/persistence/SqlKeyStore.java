package software.ulpgc.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.matchservice.architecture.ports.KeyStore;

public class SqlKeyStore implements KeyStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlKeyStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createKeyTable());
    }

    @Override
    public void save(String code, String player, String key) {
        runner.run(dialect.saveKey(), code, player, key);
    }

    @Override
    public boolean exists(String code, String player, String key) {
        return !runner.run(dialect.existsKey(), code, player, key).isEmpty();
    }

    public interface SqlDialect {
        String createKeyTable();
        String saveKey();
        String existsKey();
    }
}
