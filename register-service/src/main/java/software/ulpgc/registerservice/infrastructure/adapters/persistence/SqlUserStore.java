package software.ulpgc.registerservice.infrastructure.adapters.persistence;

import software.ulpgc.registerservice.architecture.ports.UserStore;

public class SqlUserStore implements UserStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlUserStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createUserTable());
    }

    @Override
    public String load(String id) {
        return runner.run(dialect.load(), id).orElse(null);
    }

    @Override
    public void save(String id, String value) {
        runner.run(dialect.save(), id, value);
    }

    @Override
    public void delete(String id) {
        runner.run(dialect.delete(), id);
    }

    @Override
    public boolean exists(String id) {
        return runner.run(dialect.load(), id).isPresent();
    }

    @Override
    public boolean existsUsername(String username) {
        return runner.run(dialect.existsUsername(), username).isPresent();
    }

    @Override
    public boolean existsEmail(String email) {
        return runner.run(dialect.existsEmail(), email).isPresent();
    }

    public interface SqlDialect {
        String createUserTable();
        String load();
        String save();
        String delete();
        String existsUsername();
        String existsEmail();
    }
}
