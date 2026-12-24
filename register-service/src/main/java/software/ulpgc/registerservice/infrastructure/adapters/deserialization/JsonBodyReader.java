package software.ulpgc.registerservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class JsonBodyReader {
    private final Gson gson = new Gson();

    public Map<String, String> read(String body) {
        return fieldsOf(body).entrySet().stream()
                .filter(field -> field.getValue().isJsonPrimitive())
                .collect(Collectors.toMap(Map.Entry::getKey, field -> field.getValue().getAsString()));
    }

    private JsonObject fieldsOf(String body) {
        return Optional.ofNullable(gson.fromJson(body, JsonObject.class)).orElseGet(JsonObject::new);
    }
}
