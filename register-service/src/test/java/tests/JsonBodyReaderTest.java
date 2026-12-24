package tests;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonBodyReader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JsonBodyReaderTest {
    private final JsonBodyReader reader = new JsonBodyReader();

    @Test
    @DisplayName("Reads text and number fields as text")
    void shouldReadFields() {
        assertThat(reader.read("{\"username\":\"ana_1\",\"age\":20}"))
                .containsEntry("username", "ana_1")
                .containsEntry("age", "20");
    }

    @Test
    @DisplayName("An empty body has no fields")
    void shouldReadEmptyBody() {
        assertThat(reader.read("")).isEmpty();
    }

    @Test
    @DisplayName("Null fields and nested objects are ignored")
    void shouldIgnoreFieldsWithoutText() {
        assertThat(reader.read("{\"name\":\"Ana\",\"playerId\":null,\"email\":{}}"))
                .containsOnlyKeys("name");
    }

    @Test
    @DisplayName("Malformed JSON is rejected")
    void shouldRejectMalformedJson() {
        assertThatThrownBy(() -> reader.read("{username")).isInstanceOf(JsonParseException.class);
    }

    @Test
    @DisplayName("A JSON list is rejected")
    void shouldRejectList() {
        assertThatThrownBy(() -> reader.read("[1]")).isInstanceOf(JsonParseException.class);
    }
}
