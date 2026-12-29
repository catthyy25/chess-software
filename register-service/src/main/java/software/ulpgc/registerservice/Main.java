package software.ulpgc.registerservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.ProfileEditor;
import software.ulpgc.registerservice.architecture.domain.UserFactory;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.exceptions.PlayerServiceException;
import software.ulpgc.registerservice.architecture.operations.DeleteUserOperation;
import software.ulpgc.registerservice.architecture.operations.RegisterUserOperation;
import software.ulpgc.registerservice.architecture.operations.RetrieveUserOperation;
import software.ulpgc.registerservice.architecture.operations.UpdateUserOperation;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.PlayerGateway;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.deserialization.UserDeserializer;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;
import software.ulpgc.registerservice.infrastructure.adapters.http.HttpPlayerGateway;
import software.ulpgc.registerservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.registerservice.infrastructure.adapters.persistence.SqlUserStore;
import software.ulpgc.registerservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.registerservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserResponseSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final UserStore store = createStore();
    private static final UserSerializer storeSerializer = new JsonUserSerializer();
    private static final UserSerializer responseSerializer = new JsonUserResponseSerializer();
    private static final UserDeserializer deserializer = new JsonUserDeserializer();
    private static final PasswordHasher hasher = new Sha256PasswordHasher();
    private static final PlayerGateway players = new HttpPlayerGateway("http://" + host("PLAYER_HOST") + ":8081");
    private static final ProfileEditor editor = new ProfileEditor(hasher, players);
    private static final UserValidator validator = new UserValidator();

    static void main() {
        Javalin.create(Main::init).start(8082);
    }

    private static UserStore createStore() {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://" + host("MYSQL_HOST") + ":3306/register_db",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
            return new SqlUserStore(new SqlRunner(connection), new MySqlDialect());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static String host(String variable) {
        return System.getenv().getOrDefault(variable, "localhost");
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/users", c -> execute(c,
                new RegisterUserOperation(store, storeSerializer, responseSerializer, new UserFactory(hasher, players), validator)));
        config.routes.put("/users/{id}", c -> execute(c, new UpdateUserOperation(
                store, deserializer, storeSerializer, responseSerializer, validator, editor)));
        config.routes.delete("/users/{id}", c -> execute(c, new DeleteUserOperation(store, deserializer, editor)));
        config.routes.get("/users/{id}", c -> execute(c, new RetrieveUserOperation(store, deserializer, responseSerializer)));
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
        config.routes.exception(PlayerServiceException.class, (e, c) -> c.status(503).result(e.getMessage()));
    }

    private static void execute(Context context, UseCase usecase) {
        UseCase.Output output = usecase.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}