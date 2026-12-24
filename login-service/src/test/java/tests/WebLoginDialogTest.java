package tests;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.loginservice.infrastructure.adapters.WebLoginDialog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class WebLoginDialogTest {

    @Test
    @DisplayName("Reads the login and the password from the body")
    void shouldReadCredentials() {
        WebLoginDialog dialog = new WebLoginDialog("{\"login\":\"user_1\",\"password\":\"test-password\"}");
        assertThat(dialog.username()).isEqualTo("user_1");
        assertThat(dialog.password()).isEqualTo("test-password");
    }

    @Test
    @DisplayName("An empty body has no credentials")
    void shouldReadEmptyBody() {
        assertThat(new WebLoginDialog("").username()).isNull();
        assertThat(new WebLoginDialog("").password()).isNull();
    }

    @Test
    @DisplayName("Malformed JSON is rejected")
    void shouldRejectMalformedJson() {
        assertThatThrownBy(() -> new WebLoginDialog("{login")).isInstanceOf(JsonParseException.class);
    }
}
