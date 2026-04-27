package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.DeleteTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.DeleteTasklistOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteTasklistUseCaseTest {

    @Mock
    private FindTasklistOutputGateway findTasklistOutputGateway;

    @Mock
    private DeleteTasklistOutputGateway deleteTasklistOutputGateway;

    @Mock
    private DeleteTaskOutputGateway deleteTaskOutputGateway;

    private DeleteTasklistUseCase deleteTasklistUseCase;

    @BeforeEach
    void setUp() {
        deleteTasklistUseCase = new DeleteTasklistUseCase(
                findTasklistOutputGateway,
                deleteTasklistOutputGateway,
                deleteTaskOutputGateway
        );
    }

    @Test
    void shouldDeleteTasklistWithCascadeSuccessfully() {
        String tasklistId = "list-123";
        String userId = "user-123";

        Tasklist existing = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId(userId)
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(existing));

        deleteTasklistUseCase.delete(tasklistId, userId);

        InOrder inOrder = inOrder(deleteTaskOutputGateway, deleteTasklistOutputGateway);
        inOrder.verify(deleteTaskOutputGateway).deleteByTasklistId(tasklistId);
        inOrder.verify(deleteTasklistOutputGateway).delete(tasklistId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTasklistDoesNotExist() {
        when(findTasklistOutputGateway.findById("nonexistent-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteTasklistUseCase.delete("nonexistent-id", "user-123"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tasklist not found");

        verify(findTasklistOutputGateway).findById("nonexistent-id");
        verify(deleteTaskOutputGateway, never()).deleteByTasklistId(any());
        verify(deleteTasklistOutputGateway, never()).delete(any());
    }

    @Test
    void shouldThrowAccessDeniedExceptionWhenUserIsNotOwner() {
        String tasklistId = "list-123";

        Tasklist existing = Tasklist.builder()
                .id(tasklistId)
                .name("Trabalho")
                .userId("owner-user")
                .build();

        when(findTasklistOutputGateway.findById(tasklistId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> deleteTasklistUseCase.delete(tasklistId, "other-user"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(findTasklistOutputGateway).findById(tasklistId);
        verify(deleteTaskOutputGateway, never()).deleteByTasklistId(any());
        verify(deleteTasklistOutputGateway, never()).delete(any());
    }
}
