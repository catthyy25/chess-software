package software.ulpgc.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.playerservice.architecture.ports.PlayerStore;

public class SqlPlayerStore implements PlayerStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlPlayerStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createPlayerTable());
    }

    @Override
    public String load(String id) {
        return runner.run(dialect.load(), id).stream().findFirst().orElse(null);
    }

    @Override
    public void save(String id, String player) {
        runner.run(dialect.save(), id, player);
    }

    @Override
    public boolean exists(String id) {
        return !runner.run(dialect.load(), id).isEmpty();
    }

    public interface SqlDialect {
        String createPlayerTable();
        String load();
        String save();
    }
}
