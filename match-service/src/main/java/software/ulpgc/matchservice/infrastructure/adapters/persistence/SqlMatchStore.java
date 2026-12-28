package software.ulpgc.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.matchservice.architecture.ports.MatchStore;

import java.util.List;

public class SqlMatchStore implements MatchStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlMatchStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createMatchTable());
    }

    @Override
    public String load(String code) {
        return runner.run(dialect.load(), code).stream().findFirst().orElse(null);
    }

    @Override
    public List<String> loadAllOf(String player) {
        return runner.run(dialect.loadAllOf(), player);
    }

    @Override
    public void save(String code, String value) {
        runner.run(dialect.save(), code, value);
    }

    @Override
    public void delete(String code) {
        runner.run(dialect.delete(), code);
    }

    @Override
    public boolean exists(String code) {
        return !runner.run(dialect.load(), code).isEmpty();
    }

    public interface SqlDialect {
        String createMatchTable();
        String load();
        String loadAllOf();
        String save();
        String delete();
    }
}
