package software.ulpgc.matchservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.matchservice.architecture.domain.ResultRecorder;
import software.ulpgc.matchservice.architecture.operations.RetrieveHistoryOperation;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.CodeGenerator;
import software.ulpgc.matchservice.architecture.domain.ColorChooser;
import software.ulpgc.matchservice.architecture.domain.PresenceMonitor;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.exceptions.GameServiceException;
import software.ulpgc.matchservice.architecture.operations.CancelMatchOperation;
import software.ulpgc.matchservice.architecture.operations.CheckPresenceOperation;
import software.ulpgc.matchservice.architecture.operations.CreateMatchOperation;
import software.ulpgc.matchservice.architecture.operations.JoinMatchOperation;
import software.ulpgc.matchservice.architecture.operations.PlayMatchOperation;
import software.ulpgc.matchservice.architecture.operations.RetrieveMatchOperation;
import software.ulpgc.matchservice.architecture.operations.actions.MoveAction;
import software.ulpgc.matchservice.architecture.operations.actions.ResignAction;
import software.ulpgc.matchservice.architecture.ports.GameGateway;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;
import software.ulpgc.matchservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonMatchDeserializer;
import software.ulpgc.matchservice.infrastructure.adapters.http.HttpGameGateway;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.InMemoryPresenceStore;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.SqlKeyStore;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.SqlMatchStore;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.matchservice.infrastructure.adapters.persistence.dialects.MySqlKeyDialect;
import software.ulpgc.matchservice.infrastructure.adapters.serialization.JsonMatchSerializer;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.random.RandomGenerator;
import java.time.Clock;

public class Main {
    private static final SqlRunner runner = new SqlRunner(connect());
    private static final MatchStore store = new SqlMatchStore(runner, new MySqlDialect());
    private static final SeatKeys keys = new SeatKeys(new SqlKeyStore(runner, new MySqlKeyDialect()));
    private static final MatchSerializer serializer = new JsonMatchSerializer();
    private static final MatchDeserializer deserializer = new JsonMatchDeserializer();
    private static final GameGateway games = new HttpGameGateway("http://" + host("GAME_HOST") + ":8080");
    private static final RandomGenerator random = new SecureRandom();
    private static final ResultRecorder recorder = new ResultRecorder(store, serializer, Clock.systemUTC());
    private static final PresenceMonitor presence = new PresenceMonitor(new InMemoryPresenceStore(), Clock.systemUTC());

    static void main() {
        Javalin.create(Main::init).start(8084);
    }

    private static Connection connect() {
        try {
            return DriverManager.getConnection("jdbc:mysql://" + host("MYSQL_HOST") + ":3306/register_db",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static String host(String variable) {
        return System.getenv().getOrDefault(variable, "localhost");
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/matches", c -> execute(c, new CreateMatchOperation(
                store, serializer, new CodeGenerator(store, random), new ColorChooser(random), keys)));
        config.routes.get("/matches", c -> execute(c, new RetrieveHistoryOperation(store, deserializer, serializer)));
        config.routes.get("/matches/{code}", c -> execute(c, new RetrieveMatchOperation(store)));
        config.routes.delete("/matches/{code}", c -> execute(c, new CancelMatchOperation(store, deserializer, keys)));
        config.routes.post("/matches/{code}/players", c -> execute(c, new JoinMatchOperation(store, deserializer, serializer, games, keys)));
        config.routes.put("/matches/{code}/moves/{move}", c -> execute(c, new PlayMatchOperation(store, deserializer, new MoveAction(games), recorder, keys)));
        config.routes.post("/matches/{code}/resignation", c -> execute(c, new PlayMatchOperation(store, deserializer, new ResignAction(games), recorder, keys)));
        config.routes.put("/matches/{code}/presence", c -> execute(c, new CheckPresenceOperation(store, deserializer, keys, presence)));
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
        config.routes.exception(GameServiceException.class, (e, c) -> c.status(503).result(e.getMessage()));
    }

    private static void execute(Context context, UseCase usecase) {
        UseCase.Output output = usecase.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}
