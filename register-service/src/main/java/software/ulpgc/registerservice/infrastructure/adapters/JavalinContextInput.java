package software.ulpgc.registerservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonBodyReader;

import java.util.Map;

public class JavalinContextInput implements UseCase.Input {
    private final Map<String, String> pathParams;
    private final Map<String, String> body;

    public JavalinContextInput(Context context) {
        this.pathParams = context.pathParamMap();
        this.body = new JsonBodyReader().read(context.body());
    }

    @Override
    public String get(String key) {
        return pathParams.containsKey(key) ? pathParams.get(key) : body.get(key);
    }
}
