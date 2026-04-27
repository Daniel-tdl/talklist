package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.CreateTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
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
class CreateTaskUseCaseTest {

    @Mock
    private CreateTaskOutputGateway createTaskOutputGateway;

    @Mock
    private FindTasklistOutputGateway findTasklistOutputGateway;

    private CreateTaskUseCase createTaskUseCase;

    @BeforeEach
    void setUp() {
        createTaskUseCase = new CreateTaskUseCase(createTaskOutputGateway, findTasklistOutputGateway);
    }

    @Test
    void shouldCreateTaskSuccessfully() {
        String tasklistId = "list-123";
        String userId = "user-123";

        Task input = Task.builder()
                .title("Implementar login")
                .description("Criar tela de login")
                .tasklistId(tasklistId)
                .userId(userId)
                .build();

        Tasklist tasklist = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId(userId)
                .build();

        Task created = Task.builder()
                .id("task-123")
                .title("Implementar login")
                .description("Criar tela de login")
                .completed(false)
                .tasklistId(tasklistId)
                .userId(userId)
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(tasklist));
        when(createTaskOutputGateway.create(any(Task.class))).thenReturn(created);

        Task result = createTaskUseCase.create(input);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Implementar login");
        assertThat(result.getTasklistId()).isEqualTo(tasklistId);

        verify(findTasklistOutputGateway).findById(tasklistId);
        verify(createTaskOutputGateway).create(any(Task.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTasklistDoesNotExist() {
        Task input = Task.builder()
                .title("Implementar login")
                .tasklistId("nonexistent-id")
                .userId("user-123")
                .build();

        when(findTasklistOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createTaskUseCase.create(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tasklist not found");

        verify(findTasklistOutputGateway).findById("nonexistent-id");
        verify(createTaskOutputGateway, never()).create(any());
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenTasklistBelongsToAnotherUser() {
        String tasklistId = "list-123";

        Task input = Task.builder()
                .title("Implementar login")
                .tasklistId(tasklistId)
                .userId("other-user")
                .build();

        Tasklist tasklist = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId("owner-user")
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(tasklist));

        assertThatThrownBy(() -> createTaskUseCase.create(input))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTasklistOutputGateway).findById(tasklistId);
        verify(createTaskOutputGateway, never()).create(any());
    }
}
