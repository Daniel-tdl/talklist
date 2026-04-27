package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UpdateTasklistOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateTasklistUseCaseTest {

    @Mock
    private FindTasklistOutputGateway findTasklistOutputGateway;

    @Mock
    private UpdateTasklistOutputGateway updateTasklistOutputGateway;

    private UpdateTasklistUseCase updateTasklistUseCase;

    @BeforeEach
    void setUp() {
        updateTasklistUseCase = new UpdateTasklistUseCase(findTasklistOutputGateway, updateTasklistOutputGateway);
    }

    @Test
    void shouldUpdateTasklistSuccessfully() {
        String tasklistId = "list-123";
        String userId = "user-123";

        Tasklist input = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho Atualizado")
                .userId(userId)
                .build();

        Tasklist existing = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId(userId)
                .build();

        Tasklist updated = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho Atualizado")
                .userId(userId)
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(existing));
        when(updateTasklistOutputGateway.update(any(Tasklist.class))).thenReturn(updated);

        Tasklist result = updateTasklistUseCase.update(input);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Trabalho Atualizado");

        verify(findTasklistOutputGateway).findById(tasklistId);
        verify(updateTasklistOutputGateway).update(any(Tasklist.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTasklistDoesNotExist() {
        Tasklist input = Tasklist.builder()
                .id("nonexistent-id")
                .name("Trabalho")
                .userId("user-123")
                .build();

        when(findTasklistOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateTasklistUseCase.update(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tasklist not found");

        verify(findTasklistOutputGateway).findById("nonexistent-id");
        verify(updateTasklistOutputGateway, never()).update(any());
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenUserIsNotOwner() {
        String tasklistId = "list-123";

        Tasklist input = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId("other-user")
                .build();

        Tasklist existing = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId("owner-user")
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> updateTasklistUseCase.update(input))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTasklistOutputGateway).findById(tasklistId);
        verify(updateTasklistOutputGateway, never()).update(any());
    }
}
