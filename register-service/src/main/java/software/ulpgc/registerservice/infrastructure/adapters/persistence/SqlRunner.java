package software.ulpgc.registerservice.infrastructure.adapters.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class SqlRunner {
    private final Connection connection;

    public SqlRunner(Connection connection) {
        this.connection = connection;
    }

    public Optional<String> run(String sql, String... values) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setString(i + 1, values[i]);
            return statement.execute() ? firstIn(statement.getResultSet()) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<String> firstIn(ResultSet result) throws SQLException {
        return result.next() ? Optional.of(result.getString(1)) : Optional.empty();
    }
}
