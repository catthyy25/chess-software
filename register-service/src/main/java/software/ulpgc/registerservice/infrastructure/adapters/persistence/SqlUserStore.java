package software.ulpgc.registerservice.infrastructure.adapters.persistence;

import software.ulpgc.registerservice.architecture.ports.UserStore;

import java.sql.*;

public class SqlUserStore implements UserStore {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlUserStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.createStatement().execute(dialect.createUserTable());
    }

    @Override
    public String load(String id) {
        try (PreparedStatement statement = connection.prepareStatement(dialect.load())) {
            statement.setString(1, id);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getString(1) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(String id, String value) {
        try (PreparedStatement statement = connection.prepareStatement(dialect.save())) {
            statement.setString(1, id);
            statement.setString(2, value);
            statement.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean exists(String id) {
        return found(dialect.exists(), id);
    }

    @Override
    public boolean existsUsername(String username) {
        return found(dialect.existsUsername(), username);
    }

    private boolean found(String sql, String value) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            return statement.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsEmail(String email){
        return found(dialect.existsEmail(), email);
    }

    public interface SqlDialect {
        String createUserTable();
        String load();
        String save();
        String exists();
        String existsUsername();
        String existsEmail();
    }
}
