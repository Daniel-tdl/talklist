package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.DeleteTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteTaskUseCaseTest {

    @Mock
    private FindTaskOutputGateway findTaskOutputGateway;

    @Mock
    private DeleteTaskOutputGateway deleteTaskOutputGateway;

    private DeleteTaskUseCase deleteTaskUseCase;

    @BeforeEach
    void setUp() {
        deleteTaskUseCase = new DeleteTaskUseCase(findTaskOutputGateway, deleteTaskOutputGateway);
    }

    @Test
    void shouldDeleteTaskSuccessfully() {
        String taskId = "task-123";
        String userId = "user-123";

        Task existing = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .tasklistId("list-123")
                .userId(userId)
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(existing));

        deleteTaskUseCase.delete(taskId, userId);

        verify(findTaskOutputGateway).findById(taskId);
        verify(deleteTaskOutputGateway).delete(taskId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTaskDoesNotExist() {
        when(findTaskOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteTaskUseCase.delete("nonexistent-id", "user-123"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found");

        verify(findTaskOutputGateway).findById("nonexistent-id");
        verify(deleteTaskOutputGateway, never()).delete(any());
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenUserIsNotOwner() {
        String taskId = "task-123";

        Task existing = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .tasklistId("list-123")
                .userId("owner-user")
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> deleteTaskUseCase.delete(taskId, "other-user"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTaskOutputGateway).findById(taskId);
        verify(deleteTaskOutputGateway, never()).delete(any());
    }
}
