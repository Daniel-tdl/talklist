package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.adapters.input.protocols.AuthResponse;
import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.output.FindUserByEmailOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidCredentialsException;
import br.com.jtech.tasklist.config.infra.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginUserUseCaseTest {

    @Mock
    private FindUserByEmailOutputGateway findUserByEmailOutputGateway;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private LoginUserUseCase loginUserUseCase;

    @BeforeEach
    void setUp() {
        loginUserUseCase = new LoginUserUseCase(
                findUserByEmailOutputGateway,
                passwordEncoder,
                jwtTokenProvider
        );
    }

    @Test
    void shouldLoginSuccessfully() {
        User user = User.builder()
                .id("uuid-123")
                .name("João Silva")
                .email("joao@email.com")
                .password("encoded-password")
                .build();

        when(findUserByEmailOutputGateway.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha123", "encoded-password")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken("uuid-123", "joao@email.com")).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken("uuid-123")).thenReturn("refresh-token");

        AuthResponse result = loginUserUseCase.login("joao@email.com", "senha123");

        assertThat(result).isNotNull();
        assertThat(result.getAccessToken()).isEqualTo("access-token");
        assertThat(result.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(result.getUser()).isNotNull();
        assertThat(result.getUser().getId()).isEqualTo("uuid-123");
        assertThat(result.getUser().getName()).isEqualTo("João Silva");
        assertThat(result.getUser().getEmail()).isEqualTo("joao@email.com");

        verify(findUserByEmailOutputGateway).findByEmail("joao@email.com");
        verify(passwordEncoder).matches("senha123", "encoded-password");
        verify(jwtTokenProvider).generateAccessToken("uuid-123", "joao@email.com");
        verify(jwtTokenProvider).generateRefreshToken("uuid-123");
    }

    @Test
    void shouldThrowInvalidCredentialsWhenUserNotFound() {
        when(findUserByEmailOutputGateway.findByEmail("unknown@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loginUserUseCase.login("unknown@email.com", "senha123"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("Invalid email or password");

        verify(findUserByEmailOutputGateway).findByEmail("unknown@email.com");
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any());
    }

    @Test
    void shouldThrowInvalidCredentialsWhenPasswordIsWrong() {
        User user = User.builder()
                .id("uuid-123")
                .name("João Silva")
                .email("joao@email.com")
                .password("encoded-password")
                .build();

        when(findUserByEmailOutputGateway.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> loginUserUseCase.login("joao@email.com", "wrong-password"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("Invalid email or password");

        verify(findUserByEmailOutputGateway).findByEmail("joao@email.com");
        verify(passwordEncoder).matches("wrong-password", "encoded-password");
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any());
    }
}
