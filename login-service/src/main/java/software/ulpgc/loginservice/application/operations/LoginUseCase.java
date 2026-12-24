package software.ulpgc.loginservice.application.operations;

import software.ulpgc.loginservice.application.UseCase;
import software.ulpgc.loginservice.application.ports.ErrorDialog;
import software.ulpgc.loginservice.application.ports.LoginDialog;
import software.ulpgc.loginservice.application.ports.SessionHandler;
import software.ulpgc.loginservice.application.ports.UserDialog;

public class LoginUseCase implements UseCase {
    private final LoginDialog input;
    private final SessionHandler sessionHandler;
    private final UserDialog output;
    private final ErrorDialog error;

    public LoginUseCase(LoginDialog input, SessionHandler sessionHandler, UserDialog output, ErrorDialog error) {
        this.input = input;
        this.sessionHandler = sessionHandler;
        this.output = output;
        this.error = error;
    }

    @Override
    public void execute() {
        if (input.username() == null || input.password() == null) {
            error.show(400, "Required fields are missing");
            return;
        }
        sessionHandler.checkUser(input.username(), input.password())
                .ifPresentOrElse(output::show, () -> error.show(401, "Invalid credentials"));
    }
}
