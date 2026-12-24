package software.ulpgc.loginservice.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.loginservice.application.domain.model.User;
import software.ulpgc.loginservice.application.ports.SessionHandler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MySqlSessionHandler implements SessionHandler {
    private static final String CHECK_USER = """
            SELECT data FROM users
            WHERE LOWER(?) IN (LOWER(username), LOWER(data ->> '$.email'))
            AND data ->> '$.password' = ?
            """;
    private final Connection connection;
    private final Sha256PasswordHasher hasher;

    public MySqlSessionHandler(Connection connection, Sha256PasswordHasher hasher) {
        this.connection = connection;
        this.hasher = hasher;
    }

    @Override
    public Optional<User> checkUser(String username, String password) {
        try (PreparedStatement statement = connection.prepareStatement(CHECK_USER)) {
            statement.setString(1, username);
            statement.setString(2, hasher.hash(password));
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? Optional.of(userFrom(resultSet.getString(1))) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private User userFrom(String json) {
        return new Gson().fromJson(json, User.class);
    }
}
