package software.ulpgc.loginservice.application.ports;

import software.ulpgc.loginservice.application.domain.model.User;

import java.util.Optional;

public interface SessionHandler {
    Optional<User> checkUser(String username, String password);
}
