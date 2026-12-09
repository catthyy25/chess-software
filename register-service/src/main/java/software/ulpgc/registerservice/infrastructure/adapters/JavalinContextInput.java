package software.ulpgc.registerservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.registerservice.architecture.UseCase;

public class JavalinContextInput implements UseCase.Input {
    private final Context context;

    public JavalinContextInput(Context context) {
        this.context = context;
    }

    @Override
    public String get(String key) {
        return context.pathParamMap().containsKey(key) ? context.pathParam(key) : context.queryParam(key);
    }
}
