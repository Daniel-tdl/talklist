package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.adapters.input.protocols.AuthResponse;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidTokenException;
import br.com.jtech.tasklist.config.infra.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenUseCaseTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private RefreshTokenUseCase refreshTokenUseCase;

    @BeforeEach
    void setUp() {
        refreshTokenUseCase = new RefreshTokenUseCase(jwtTokenProvider);
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        String oldRefreshToken = "valid-refresh-token";

        when(jwtTokenProvider.validateToken(oldRefreshToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(oldRefreshToken)).thenReturn("uuid-123");
        when(jwtTokenProvider.generateAccessToken("uuid-123", null)).thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken("uuid-123")).thenReturn("new-refresh-token");

        AuthResponse result = refreshTokenUseCase.refresh(oldRefreshToken);

        assertThat(result).isNotNull();
        assertThat(result.getAccessToken()).isEqualTo("new-access-token");
        assertThat(result.getRefreshToken()).isEqualTo("new-refresh-token");
        assertThat(result.getUser()).isNull();

        verify(jwtTokenProvider).validateToken(oldRefreshToken);
        verify(jwtTokenProvider).getUserIdFromToken(oldRefreshToken);
        verify(jwtTokenProvider).generateAccessToken("uuid-123", null);
        verify(jwtTokenProvider).generateRefreshToken("uuid-123");
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenTokenIsInvalid() {
        String invalidToken = "invalid-token";

        when(jwtTokenProvider.validateToken(invalidToken)).thenReturn(false);

        assertThatThrownBy(() -> refreshTokenUseCase.refresh(invalidToken))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("Invalid or expired refresh token");

        verify(jwtTokenProvider).validateToken(invalidToken);
        verify(jwtTokenProvider, never()).getUserIdFromToken(any());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any());
    }
}
