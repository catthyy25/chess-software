package software.ulpgc.registerservice;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.operations.RegisterUserOperation;
import software.ulpgc.registerservice.architecture.operations.RetrieveUserOperation;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;
import software.ulpgc.registerservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.registerservice.infrastructure.adapters.persistence.SqlUserStore;
import software.ulpgc.registerservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.registerservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.registerservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final UserStore store = createStore();
    private static final UserSerializer serializer = new JsonUserSerializer();
    private static final PasswordHasher hasher = new Sha256PasswordHasher();
    private static final UserValidator validator = new UserValidator();

    static void main() {
        Javalin.create(Main::init).start(8082);
    }

    private static UserStore createStore() {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/register_db",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
            return new SqlUserStore(connection, new MySqlDialect());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/users", c -> execute(c, new RegisterUserOperation(store, serializer, hasher, validator)));
        config.routes.get("/users/{id}", c -> execute(c, new RetrieveUserOperation(store)));
    }

    private static void execute(Context context, UseCase usecase) {
        UseCase.Output output = usecase.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}