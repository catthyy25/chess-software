package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.domain.UserFactory;
import software.ulpgc.registerservice.architecture.domain.UserValidator;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;

import java.util.Optional;


public class RegisterUserOperation implements UseCase {
    private final UserStore store;
    private final UserSerializer storeSerializer;
    private final UserSerializer responseSerializer;
    private final UserFactory factory;
    private final UserValidator validator;

    public RegisterUserOperation(UserStore store, UserSerializer storeSerializer, UserSerializer responseSerializer,
                                 UserFactory factory, UserValidator validator) {
        this.store = store;
        this.storeSerializer = storeSerializer;
        this.responseSerializer = responseSerializer;
        this.factory = factory;
        this.validator = validator;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> error = validator.errorIn(input);
        if (error.isPresent()) return new Response(400, error.get().getBytes());
        if (store.existsUsername(input.get("username")))
            return new Response(409, "Username already exists".getBytes());
        if (store.existsEmail(input.get("email")))
            return new Response(409, "Email already exists".getBytes());
        User user = factory.userFrom(input);
        store.save(user.id(), storeSerializer.serialize(user));
        return new Response(201, responseSerializer.serialize(user).getBytes());
    }
}