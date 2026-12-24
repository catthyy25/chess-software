package software.ulpgc.loginservice.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.loginservice.application.ports.LoginDialog;

import java.util.Optional;

public class WebLoginDialog implements LoginDialog {
    private final Credentials credentials;

    public WebLoginDialog(String body) {
        this.credentials = Optional.ofNullable(new Gson().fromJson(body, Credentials.class))
                .orElseGet(() -> new Credentials(null, null));
    }

    @Override
    public String username() {
        return credentials.login();
    }

    @Override
    public String password() {
        return credentials.password();
    }

    private record Credentials(String login, String password) {
    }
}
