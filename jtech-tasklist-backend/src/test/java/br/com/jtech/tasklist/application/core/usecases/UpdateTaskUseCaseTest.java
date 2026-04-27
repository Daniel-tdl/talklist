package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UpdateTaskOutputGateway;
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
class UpdateTaskUseCaseTest {

    @Mock
    private FindTaskOutputGateway findTaskOutputGateway;

    @Mock
    private UpdateTaskOutputGateway updateTaskOutputGateway;

    private UpdateTaskUseCase updateTaskUseCase;

    @BeforeEach
    void setUp() {
        updateTaskUseCase = new UpdateTaskUseCase(findTaskOutputGateway, updateTaskOutputGateway);
    }

    @Test
    void shouldUpdateTaskSuccessfully() {
        String taskId = "task-123";
        String userId = "user-123";

        Task input = Task.builder()
                .id(taskId)
                .title("Implementar login v2")
                .description("Atualizado")
                .completed(true)
                .tasklistId("list-123")
                .userId(userId)
                .build();

        Task existing = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .description("Criar tela de login")
                .completed(false)
                .tasklistId("list-123")
                .userId(userId)
                .build();

        Task updated = Task.builder()
                .id(taskId)
                .title("Implementar login v2")
                .description("Atualizado")
                .completed(true)
                .tasklistId("list-123")
                .userId(userId)
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(existing));
        when(updateTaskOutputGateway.update(any(Task.class))).thenReturn(updated);

        Task result = updateTaskUseCase.update(input);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Implementar login v2");
        assertThat(result.getCompleted()).isTrue();

        verify(findTaskOutputGateway).findById(taskId);
        verify(updateTaskOutputGateway).update(any(Task.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTaskDoesNotExist() {
        Task input = Task.builder()
                .id("nonexistent-id")
                .title("Implementar login")
                .userId("user-123")
                .build();

        when(findTaskOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateTaskUseCase.update(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found");

        verify(findTaskOutputGateway).findById("nonexistent-id");
        verify(updateTaskOutputGateway, never()).update(any());
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenUserIsNotOwner() {
        String taskId = "task-123";

        Task input = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .userId("other-user")
                .build();

        Task existing = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .tasklistId("list-123")
                .userId("owner-user")
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> updateTaskUseCase.update(input))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTaskOutputGateway).findById(taskId);
        verify(updateTaskOutputGateway, never()).update(any());
    }
}
