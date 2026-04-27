package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindTaskUseCaseTest {

    @Mock
    private FindTaskOutputGateway findTaskOutputGateway;

    private FindTaskUseCase findTaskUseCase;

    @BeforeEach
    void setUp() {
        findTaskUseCase = new FindTaskUseCase(findTaskOutputGateway);
    }

    @Test
    void shouldFindTasksByTasklistIdSuccessfully() {
        String tasklistId = "list-123";
        String userId = "user-123";

        List<Task> tasks = List.of(
                Task.builder().id("task-1").title("Task 1").tasklistId(tasklistId).userId(userId).build(),
                Task.builder().id("task-2").title("Task 2").tasklistId(tasklistId).userId(userId).build()
        );

        when(findTaskOutputGateway.findByTasklistId(tasklistId, userId)).thenReturn(tasks);

        List<Task> result = findTaskUseCase.findByTasklistId(tasklistId, userId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Task 1");
        assertThat(result.get(1).getTitle()).isEqualTo("Task 2");

        verify(findTaskOutputGateway).findByTasklistId(tasklistId, userId);
    }

    @Test
    void shouldFindTaskByIdSuccessfully() {
        String taskId = "task-123";
        String userId = "user-123";

        Task task = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .description("Criar tela de login")
                .completed(false)
                .tasklistId("list-123")
                .userId(userId)
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(task));

        Task result = findTaskUseCase.findById(taskId, userId);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Implementar login");
        assertThat(result.getId()).isEqualTo(taskId);

        verify(findTaskOutputGateway).findById(taskId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTaskDoesNotExist() {
        when(findTaskOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> findTaskUseCase.findById("nonexistent-id", "user-123"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found");

        verify(findTaskOutputGateway).findById("nonexistent-id");
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenUserIsNotOwner() {
        String taskId = "task-123";

        Task task = Task.builder()
                .id(taskId)
                .title("Implementar login")
                .tasklistId("list-123")
                .userId("owner-user")
                .build();

        when(findTaskOutputGateway.findById(taskId)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> findTaskUseCase.findById(taskId, "other-user"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTaskOutputGateway).findById(taskId);
    }
}
