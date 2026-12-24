package software.ulpgc.loginservice.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.loginservice.application.domain.model.User;
import software.ulpgc.loginservice.application.ports.UserDialog;
import software.ulpgc.loginservice.application.ports.UserSerializer;

public class WebUserDialog implements UserDialog {
    private final Context context;
    private final UserSerializer serializer;

    public WebUserDialog(Context context, UserSerializer serializer) {
        this.context = context;
        this.serializer = serializer;
    }

    @Override
    public void show(User user) {
        context.status(200).result(serializer.serialize(user));
    }
}
