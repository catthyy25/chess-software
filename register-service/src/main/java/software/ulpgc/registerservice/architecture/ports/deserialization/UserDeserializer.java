package software.ulpgc.registerservice.architecture.ports.deserialization;

import software.ulpgc.registerservice.architecture.model.User;

public interface UserDeserializer {
    User deserialize(String value);
}
