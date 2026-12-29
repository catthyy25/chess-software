package software.ulpgc.playerservice.infrastructure.adapters.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqlRunner {
    private final Connection connection;

    public SqlRunner(Connection connection) {
        this.connection = connection;
    }

    public List<String> run(String sql, String... values) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setString(i + 1, values[i]);
            return statement.execute() ? valuesIn(statement.getResultSet()) : List.of();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> valuesIn(ResultSet result) throws SQLException {
        List<String> values = new ArrayList<>();
        while (result.next()) values.add(result.getString(1));
        return values;
    }
}
