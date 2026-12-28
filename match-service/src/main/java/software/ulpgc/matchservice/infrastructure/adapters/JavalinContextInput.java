package software.ulpgc.matchservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.infrastructure.adapters.deserialization.JsonBodyReader;

import java.util.Map;

public class JavalinContextInput implements UseCase.Input {
    private final Map<String, String> pathParams;
    private final Map<String, String> body;
    private final Context context;

    public JavalinContextInput(Context context) {
        this.pathParams = context.pathParamMap();
        this.body = new JsonBodyReader().read(context.body());
        this.context = context;
    }

    @Override
    public String get(String key) {
        if (pathParams.containsKey(key)) return pathParams.get(key);
        return body.containsKey(key) ? body.get(key) : context.queryParam(key);
    }
}
