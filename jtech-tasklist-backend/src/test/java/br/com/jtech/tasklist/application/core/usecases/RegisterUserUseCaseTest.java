package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.output.CreateUserOutputGateway;
import br.com.jtech.tasklist.application.ports.output.ExistsUserByEmailOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.EmailAlreadyExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private CreateUserOutputGateway createUserOutputGateway;

    @Mock
    private ExistsUserByEmailOutputGateway existsUserByEmailOutputGateway;

    @Mock
    private PasswordEncoder passwordEncoder;

    private RegisterUserUseCase registerUserUseCase;

    @BeforeEach
    void setUp() {
        registerUserUseCase = new RegisterUserUseCase(
                createUserOutputGateway,
                existsUserByEmailOutputGateway,
                passwordEncoder
        );
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        User input = User.builder()
                .name("João Silva")
                .email("joao@email.com")
                .password("senha123")
                .build();

        User saved = User.builder()
                .id("uuid-123")
                .name("João Silva")
                .email("joao@email.com")
                .password("encoded-password")
                .build();

        when(existsUserByEmailOutputGateway.existsByEmail("joao@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("encoded-password");
        when(createUserOutputGateway.create(any(User.class))).thenReturn(saved);

        User result = registerUserUseCase.register(input);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("uuid-123");
        assertThat(result.getName()).isEqualTo("João Silva");
        assertThat(result.getEmail()).isEqualTo("joao@email.com");
        assertThat(result.getPassword()).isEqualTo("encoded-password");

        verify(existsUserByEmailOutputGateway).existsByEmail("joao@email.com");
        verify(passwordEncoder).encode("senha123");
        verify(createUserOutputGateway).create(any(User.class));
    }

    @Test
    void shouldThrowEmailAlreadyExistsExceptionWhenEmailIsDuplicate() {
        User input = User.builder()
                .name("João Silva")
                .email("joao@email.com")
                .password("senha123")
                .build();

        when(existsUserByEmailOutputGateway.existsByEmail("joao@email.com")).thenReturn(true);

        assertThatThrownBy(() -> registerUserUseCase.register(input))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("joao@email.com");

        verify(existsUserByEmailOutputGateway).existsByEmail("joao@email.com");
        verify(createUserOutputGateway, never()).create(any());
        verify(passwordEncoder, never()).encode(any());
    }
}
