package software.ulpgc.gameservice;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.gameservice.architecture.UseCase;
import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.domain.LegalMoveDetector;
import software.ulpgc.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.gameservice.architecture.domain.StatusDetector;
import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.deserialization.GameDeserializer;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;
import software.ulpgc.gameservice.architecture.operations.CreateGameOperation;
import software.ulpgc.gameservice.architecture.operations.ResignGameOperation;
import software.ulpgc.gameservice.architecture.operations.RetrieveGameOperation;
import software.ulpgc.gameservice.architecture.operations.RetrieveMovesOperation;
import software.ulpgc.gameservice.architecture.operations.RetrieveStatusOperation;
import software.ulpgc.gameservice.architecture.operations.UpdateGameOperation;
import software.ulpgc.gameservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.gameservice.infrastructure.adapters.deserialization.*;
import software.ulpgc.gameservice.infrastructure.adapters.persistence.SqlGameStore;
import software.ulpgc.gameservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.gameservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.gameservice.infrastructure.adapters.serialization.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final SqlRunner runner = new SqlRunner(connect());
    private static final GameSerializer serializer = new FenGameSerializer(
            new FenPositionSerializer(new FenBoardSerializer(), new FenStateSerializer()));
    private static final GameDeserializer deserializer = new FenGameDeserializer(
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
    private static final LegalMoveDetector legalMoves = new LegalMoveDetector(new MoveValidator());
    private static final StatusDetector status = new StatusDetector(new CheckDetector(new PieceRule()), legalMoves);

    static void main() {
        Javalin.create(Main::init).start(8080);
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
        addRoutes(config, "/games", new SqlGameStore(runner, new MySqlDialect("games")));
        addRoutes(config, "/local-games", new SqlGameStore(runner, new MySqlDialect("local_games")));
    }

    private static void addRoutes(JavalinConfig config, String path, GameStore store) {
        config.routes.post(path, c -> execute(c, new CreateGameOperation(store, serializer)));
        config.routes.get(path + "/{id}", c -> execute(c, new RetrieveGameOperation(store)));
        config.routes.put(path + "/{id}/{move}", c -> execute(c, new UpdateGameOperation(
                store, deserializer, serializer, new CoordinateMoveDeserializer(), new MoveValidator(), status)));
        config.routes.post(path + "/{id}/resignation", c -> execute(c, new ResignGameOperation(store, deserializer, serializer, status)));
        config.routes.get(path + "/{id}/moves", c -> execute(c, new RetrieveMovesOperation(store, deserializer, legalMoves)));
        config.routes.get(path + "/{id}/status", c -> execute(c, new RetrieveStatusOperation(store, deserializer, status)));
    }

    private static void execute(Context context, UseCase usecase) {
        UseCase.Output output = usecase.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}