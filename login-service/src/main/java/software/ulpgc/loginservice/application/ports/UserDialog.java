package software.ulpgc.loginservice.application.ports;

import software.ulpgc.loginservice.application.domain.model.User;

public interface UserDialog {
    void show(User user);
}
