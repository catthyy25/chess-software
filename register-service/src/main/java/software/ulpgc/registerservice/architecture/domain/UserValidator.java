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
    private final List<Rule> profileRules = List.of(
            new Rule(input -> isBlank(input.get("name")), "Required fields are missing"),
            new Rule(input -> !matches(USERNAME, input.get("username")), "Invalid username"),
            new Rule(input -> !matches(EMAIL, input.get("email")), "Invalid email"));
    private final List<Rule> accountRules = List.of(
            new Rule(input -> isBlank(input.get("password")), "Required fields are missing"),
            new Rule(input -> !matches(AGE, input.get("age")), "Invalid age"),
            new Rule(input -> !isType(input.get("type")), "Invalid user type"));

    public Optional<String> errorIn(UseCase.Input input) {
        return profileErrorIn(input).or(() -> firstErrorIn(accountRules, input));
    }

    public Optional<String> profileErrorIn(UseCase.Input input) {
        return firstErrorIn(profileRules, input);
    }

    private Optional<String> firstErrorIn(List<Rule> rules, UseCase.Input input) {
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