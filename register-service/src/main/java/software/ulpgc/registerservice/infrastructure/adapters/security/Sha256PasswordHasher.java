package software.ulpgc.registerservice.infrastructure.adapters.security;

import software.ulpgc.registerservice.architecture.ports.PasswordHasher;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Sha256PasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        return HexFormat.of().formatHex(sha256().digest(password.getBytes(StandardCharsets.UTF_8)));
    }

    private MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
