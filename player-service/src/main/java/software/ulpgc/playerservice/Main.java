package software.ulpgc.playerservice;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.playerservice.architecture.UseCase;
import software.ulpgc.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.playerservice.architecture.operations.CreateGuestOperation;
import software.ulpgc.playerservice.architecture.operations.CreatePlayerOperation;
import software.ulpgc.playerservice.architecture.operations.RetrievePlayerOperation;
import software.ulpgc.playerservice.architecture.operations.UpdatePlayerOperation;
import software.ulpgc.playerservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.playerservice.infrastructure.adapters.deserialization.JsonPlayerDeserializer;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.SqlPlayerStore;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.playerservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.playerservice.infrastructure.adapters.serialization.JsonPlayerSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final PlayerStore store = createStore();

    static void main() {
        Javalin.create(Main::init).start(8081);
    }

    private static PlayerStore createStore() {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://" + host("MYSQL_HOST") + ":3306/register_db",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
            return new SqlPlayerStore(new SqlRunner(connection), new MySqlDialect());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static String host(String variable) {
        return System.getenv().getOrDefault(variable, "localhost");
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/players", c -> execute(c, new CreatePlayerOperation(store, new JsonPlayerSerializer())));
        config.routes.get("/players/{id}", c -> execute(c, new RetrievePlayerOperation(store)));
        config.routes.post("/players/guest", c -> execute(c, new CreateGuestOperation(store, new JsonPlayerSerializer())));
        config.routes.put("/players/{id}", c -> execute(c, new UpdatePlayerOperation(store, new JsonPlayerSerializer(), new JsonPlayerDeserializer())));
    }

    private static void execute(Context context, UseCase usecase) {
        UseCase.Output output = usecase.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}