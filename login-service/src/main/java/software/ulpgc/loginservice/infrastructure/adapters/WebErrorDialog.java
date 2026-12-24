package software.ulpgc.loginservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.loginservice.application.ports.ErrorDialog;

public class WebErrorDialog implements ErrorDialog {
    private final Context context;

    public WebErrorDialog(Context context) {
        this.context = context;
    }

    @Override
    public void show(int status, String message) {
        context.status(status).result(message);
    }
}
