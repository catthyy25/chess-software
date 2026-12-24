package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.deserialization.PlayerDeserializer;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;
import software.ulpgc.playerservice.infrastructure.adapters.deserialization.JsonPlayerDeserializer;
import software.ulpgc.playerservice.infrastructure.adapters.serialization.JsonPlayerSerializer;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonPlayerSerializerTest {
    private final PlayerSerializer serializer = new JsonPlayerSerializer();
    private final PlayerDeserializer deserializer = new JsonPlayerDeserializer();

    @Test
    @DisplayName("A player stays the same after being serialized and deserialized")
    void shouldRoundTrip() {
        Player player = new Player("1", "Ana", "cat.png", "ana@mail.com");
        assertThat(deserializer.deserialize(serializer.serialize(player))).isEqualTo(player);
    }
}