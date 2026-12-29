package software.ulpgc.gameservice.infrastructure.adapters.persistence;

import software.ulpgc.gameservice.architecture.ports.GameStore;

public class SqlGameStore implements GameStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlGameStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createGameTable());
    }

    @Override
    public String load(String id) {
        return runner.run(dialect.load(), id).stream().findFirst().orElse(null);
    }

    @Override
    public void save(String id, String game) {
        runner.run(dialect.save(), id, game);
    }

    @Override
    public boolean exists(String id) {
        return !runner.run(dialect.load(), id).isEmpty();
    }

    public interface SqlDialect {
        String createGameTable();
        String load();
        String save();
    }
}
