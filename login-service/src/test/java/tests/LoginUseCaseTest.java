package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.loginservice.application.domain.model.User;
import software.ulpgc.loginservice.application.operations.LoginUseCase;
import software.ulpgc.loginservice.application.ports.LoginDialog;
import software.ulpgc.loginservice.application.ports.SessionHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginUseCaseTest {
    private static final User VALID_USER = new User("1", "Test User", 20, "user@mail.com", "user_1", "Player", null);
    private static final SessionHandler SESSION_HANDLER = (username, password) ->
            Optional.of(VALID_USER).filter(user -> user.username().equals(username) && password.equals("test-password"));
    private final List<Object> shown = new ArrayList<>();

    @Test
    @DisplayName("Valid credentials show the user")
    void shouldShowUser() {
        login("user_1", "test-password");
        assertThat(shown).containsExactly(VALID_USER);
    }

    @Test
    @DisplayName("A wrong password shows a 401 error")
    void shouldRejectWrongPassword() {
        login("user_1", "wrong-password");
        assertThat(shown).containsExactly("401 Invalid credentials");
    }

    @Test
    @DisplayName("An unknown user shows the same error as a wrong password")
    void shouldRejectUnknownUser() {
        login("unknown", "test-password");
        assertThat(shown).containsExactly("401 Invalid credentials");
    }

    @Test
    @DisplayName("A missing username or password shows a 400 error")
    void shouldRejectMissingFields() {
        login(null, "test-password");
        login("user_1", null);
        assertThat(shown).containsExactly("400 Required fields are missing", "400 Required fields are missing");
    }

    private void login(String username, String password) {
        new LoginUseCase(dialogWith(username, password), SESSION_HANDLER, shown::add,
                (status, message) -> shown.add(status + " " + message)).execute();
    }

    private LoginDialog dialogWith(String username, String password) {
        return new LoginDialog() {
            @Override
            public String username() {
                return username;
            }

            @Override
            public String password() {
                return password;
            }
        };
    }
}
