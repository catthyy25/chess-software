package software.ulpgc.loginservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.loginservice.application.UseCase;
import software.ulpgc.loginservice.application.operations.LoginUseCase;
import software.ulpgc.loginservice.application.ports.SessionHandler;
import software.ulpgc.loginservice.application.ports.UserSerializer;
import software.ulpgc.loginservice.infrastructure.adapters.*;

import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final SessionHandler sessionHandler = createSessionHandler();
    private static final UserSerializer serializer = new JsonUserSerializer();

    static void main() {
        Javalin.create(Main::init).start(8083);
    }

    private static SessionHandler createSessionHandler() {
        try {
            return new MySqlSessionHandler(DriverManager.getConnection("jdbc:mysql://" + host("MYSQL_HOST") + ":3306/register_db",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD")), new Sha256PasswordHasher());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static String host(String variable) {
        return System.getenv().getOrDefault(variable, "localhost");
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/login", c -> loginWith(c).execute());
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
    }

    private static UseCase loginWith(Context context) {
        return new LoginUseCase(new WebLoginDialog(context.body()), sessionHandler,
                new WebUserDialog(context, serializer), new WebErrorDialog(context));
    }
}
