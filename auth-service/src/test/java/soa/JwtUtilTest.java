package soa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import soa.config.JwtUtil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil("secret-key-must-be-at-least-32-bytes-long-12345", 3600000L);
    }

    @Test
    void generateAndValidateToken_success() {
        String token = jwtUtil.generateToken(42L, "charlie", "CREATOR");

        assertThat(token).isNotNull().isNotEmpty();

        JwtUtil.Claims claims = jwtUtil.validate(token);
        assertThat(claims.userId()).isEqualTo(42L);
        assertThat(claims.roles()).contains("CREATOR");
    }

    @Test
    void validateInvalidToken_throwsException() {
        assertThatThrownBy(() -> jwtUtil.validate("invalid.token.structure"))
                .isInstanceOf(RuntimeException.class);
    }
}
