package software.ulpgc.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.matchservice.architecture.ports.MatchStore;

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
        return runner.run(dialect.load(), code).orElse(null);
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
        return runner.run(dialect.load(), code).isPresent();
    }

    public interface SqlDialect {
        String createMatchTable();
        String load();
        String save();
        String delete();
    }
}
