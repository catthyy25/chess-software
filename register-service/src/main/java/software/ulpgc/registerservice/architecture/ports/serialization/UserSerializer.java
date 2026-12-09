package software.ulpgc.registerservice.architecture.ports.serialization;

import software.ulpgc.registerservice.architecture.model.User;

public interface UserSerializer {
    String serialize(User user);
}
