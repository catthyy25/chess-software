package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.loginservice.infrastructure.adapters.Sha256PasswordHasher;

import static org.assertj.core.api.Assertions.assertThat;

public class Sha256PasswordHasherTest {

    @Test
    @DisplayName("Hashes with SHA-256 in hexadecimal, as register-service does")
    void shouldHashWithSha256() {
        assertThat(new Sha256PasswordHasher().hash("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }
}
