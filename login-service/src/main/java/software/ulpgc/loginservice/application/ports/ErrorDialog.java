package software.ulpgc.loginservice.application.ports;

public interface ErrorDialog {
    void show(int status, String message);
}
