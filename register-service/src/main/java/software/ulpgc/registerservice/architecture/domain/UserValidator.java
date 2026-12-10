package software.ulpgc.registerservice.architecture.domain;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.model.UserType;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class UserValidator {
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern AGE = Pattern.compile("\\d{1,3}");
    private static final Pattern USERNAME = Pattern.compile("[a-zA-Z0-9_]{3,20}");
    private final List<Rule> rules = List.of(
            new Rule(input -> isBlank(input.get("name")) || isBlank(input.get("password")), "Faltan datos obligatorios"),
            new Rule(input -> !matches(USERNAME, input.get("username")), "Nombre de usuario no válido"),
            new Rule(input -> !matches(EMAIL, input.get("email")), "Email no válido"),
            new Rule(input -> !matches(AGE, input.get("age")), "Edad no válida"),
            new Rule(input -> !isType(input.get("type")), "Tipo no válido"));

    public Optional<String> errorIn(UseCase.Input input) {
        return rules.stream()
                .filter(rule -> rule.fails().test(input))
                .map(Rule::message)
                .findFirst();
    }

    private static boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value).matches();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean isType(String value) {
        return Arrays.stream(UserType.values()).anyMatch(type -> type.name().equals(value));
    }

    private record Rule(Predicate<UseCase.Input> fails, String message) {
    }
}