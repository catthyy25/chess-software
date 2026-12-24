package software.ulpgc.loginservice.infrastructure.adapters;

import software.ulpgc.loginservice.application.domain.model.User;
import software.ulpgc.loginservice.application.ports.SessionHandler;

import java.util.Optional;

public class LdapSessionHandler implements SessionHandler {
    @Override
    public Optional<User> checkUser(String username, String password) {
        return Optional.empty();
    }
}
