package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.CreateTasklistOutputGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTasklistUseCaseTest {

    @Mock
    private CreateTasklistOutputGateway createTasklistOutputGateway;

    private CreateTasklistUseCase createTasklistUseCase;

    @BeforeEach
    void setUp() {
        createTasklistUseCase = new CreateTasklistUseCase(createTasklistOutputGateway);
    }

    @Test
    void shouldCreateTasklistSuccessfully() {
        Tasklist input = Tasklist.builder()
                .name("Trabalho")
                .userId("user-123")
                .build();

        Tasklist saved = Tasklist.builder()
                .id("tasklist-uuid")
                .name("Trabalho")
                .userId("user-123")
                .build();

        when(createTasklistOutputGateway.create(any(Tasklist.class))).thenReturn(saved);

        Tasklist result = createTasklistUseCase.create(input);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("tasklist-uuid");
        assertThat(result.getName()).isEqualTo("Trabalho");
        assertThat(result.getUserId()).isEqualTo("user-123");

        verify(createTasklistOutputGateway).create(any(Tasklist.class));
    }
}
