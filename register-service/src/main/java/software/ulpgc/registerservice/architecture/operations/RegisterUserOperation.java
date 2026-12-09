package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;
import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;

import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;

public class RegisterUserOperation implements UseCase {
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern NUMBER = Pattern.compile("\\d+");
    private final UserStore store;
    private final UserSerializer serializer;

    public RegisterUserOperation(UserStore store, UserSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (isBlank(input.get("name")) || isBlank(input.get("username")) || isBlank(input.get("password")))
            return new Response(400, "Faltan datos obligatorios".getBytes());
        if (!EMAIL.matcher(valueOf(input.get("email"))).matches())
            return new Response(400, "Email no válido".getBytes());
        if (!NUMBER.matcher(valueOf(input.get("age"))).matches())
            return new Response(400, "Edad no válida".getBytes());
        if (!isType(input.get("type")))
            return new Response(400, "Tipo no válido".getBytes());
        if (store.existsUsername(input.get("username")))
            return new Response(409, "El nombre de usuario ya existe".getBytes());
        User user = userFrom(input);
        store.save(user.id(), serializer.serialize(user));
        return new Response(201, serializer.serialize(user).getBytes());
    }

    private User userFrom(Input input) {
        return new User(UUID.randomUUID().toString(), input.get("name"), Integer.parseInt(input.get("age")),
                input.get("email"), input.get("username"), input.get("password"),
                UserType.valueOf(input.get("type")), input.get("playerId"));
    }

    private boolean isType(String value) {
        return Arrays.stream(UserType.values()).anyMatch(type -> type.name().equals(value));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String valueOf(String value) {
        return value == null ? "" : value;
    }
}