package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.architecture.domain.UserValidator;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class UserValidatorTest {
    private static final Map<String, String> VALID = Map.of("name", "Ana", "age", "20", "email", "ana@mail.com",
            "username", "ana_1", "password", "test-password", "type", "Player");
    private final UserValidator validator = new UserValidator();

    @Test
    @DisplayName("Valid data has no errors")
    void shouldAcceptValidData() {
        assertThat(validator.errorIn(VALID::get)).isEmpty();
        assertThat(validator.errorIn(with("type", "Spectator")::get)).isEmpty();
    }

    @Test
    @DisplayName("The name and the password are required")
    void shouldRequireNameAndPassword() {
        assertError("name", "Required fields are missing", " ", null);
        assertError("password", "Required fields are missing", " ", null);
    }

    @Test
    @DisplayName("The username has 3 to 20 letters, numbers or underscores")
    void shouldRejectInvalidUsername() {
        assertError("username", "Invalid username", "ab", "a".repeat(21), "ana 1", "ana-1", null);
        assertThat(validator.errorIn(with("username", "a".repeat(20))::get)).isEmpty();
    }

    @Test
    @DisplayName("The email needs an at sign and a domain")
    void shouldRejectInvalidEmail() {
        assertError("email", "Invalid email", "ana", "ana@mail", "ana @mail.com", "a@b@mail.com", null);
    }

    @Test
    @DisplayName("The age is a number of up to three digits")
    void shouldRejectInvalidAge() {
        assertError("age", "Invalid age", "-1", "1000", "twenty", "", null);
    }

    @Test
    @DisplayName("The type is Player or Spectator")
    void shouldRejectInvalidType() {
        assertError("type", "Invalid user type", "player", "Admin", null);
    }

    @Test
    @DisplayName("The profile does not need password, age or type")
    void shouldCheckOnlyProfileFields() {
        assertThat(validator.profileErrorIn(Map.of("name", "Ana", "username", "ana_1", "email", "ana@mail.com")::get)).isEmpty();
        assertThat(validator.profileErrorIn(with("email", "ana")::get)).contains("Invalid email");
    }

    private void assertError(String field, String message, String... values) {
        assertThat(Stream.of(values).map(value -> validator.errorIn(with(field, value)::get)))
                .allSatisfy(error -> assertThat(error).contains(message));
    }

    private static Map<String, String> with(String field, String value) {
        Map<String, String> fields = new HashMap<>(VALID);
        fields.put(field, value);
        return fields;
    }
}
