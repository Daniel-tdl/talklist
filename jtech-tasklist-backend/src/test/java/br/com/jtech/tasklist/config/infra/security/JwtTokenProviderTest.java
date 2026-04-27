package br.com.jtech.tasklist.config.infra.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() throws Exception {
        jwtTokenProvider = new JwtTokenProvider();
        setField(jwtTokenProvider, "secret",
                "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdG9rZW4tZ2VuZXJhdGlvbi10aGF0LXNob3VsZC1iZS1hdC1sZWFzdC0yNTYtYml0cy1sb25n");
        setField(jwtTokenProvider, "accessTokenExpiration", 60000L);
        setField(jwtTokenProvider, "refreshTokenExpiration", 120000L);
        jwtTokenProvider.init();
    }

    @Test
    void shouldGenerateAccessToken() {
        String userId = UUID.randomUUID().toString();
        String email = "test@email.com";

        String token = jwtTokenProvider.generateAccessToken(userId, email);

        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void shouldGenerateRefreshToken() {
        String userId = UUID.randomUUID().toString();

        String token = jwtTokenProvider.generateRefreshToken(userId);

        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void shouldValidateValidToken() {
        String userId = UUID.randomUUID().toString();
        String token = jwtTokenProvider.generateAccessToken(userId, "test@email.com");

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void shouldReturnFalseForInvalidToken() {
        assertThat(jwtTokenProvider.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void shouldReturnFalseForNullToken() {
        assertThat(jwtTokenProvider.validateToken(null)).isFalse();
    }

    @Test
    void shouldExtractUserIdFromToken() {
        String userId = UUID.randomUUID().toString();
        String token = jwtTokenProvider.generateAccessToken(userId, "test@email.com");

        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(userId);
    }

    @Test
    void shouldExtractEmailFromToken() {
        String userId = UUID.randomUUID().toString();
        String email = "test@email.com";
        String token = jwtTokenProvider.generateAccessToken(userId, email);

        assertThat(jwtTokenProvider.getEmailFromToken(token)).isEqualTo(email);
    }

    @Test
    void shouldValidateRefreshToken() {
        String userId = UUID.randomUUID().toString();
        String token = jwtTokenProvider.generateRefreshToken(userId);

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(userId);
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
