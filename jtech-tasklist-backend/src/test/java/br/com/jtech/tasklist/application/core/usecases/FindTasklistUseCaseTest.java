package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindTasklistUseCaseTest {

    @Mock
    private FindTasklistOutputGateway findTasklistOutputGateway;

    private FindTasklistUseCase findTasklistUseCase;

    @BeforeEach
    void setUp() {
        findTasklistUseCase = new FindTasklistUseCase(findTasklistOutputGateway);
    }

    @Test
    void shouldReturnTasklistsForUser() {
        String userId = "user-123";

        List<Tasklist> tasklists = List.of(
                Tasklist.builder().id("list-1").name("Trabalho").userId(userId).build(),
                Tasklist.builder().id("list-2").name("Pessoal").userId(userId).build()
        );

        when(findTasklistOutputGateway.findByUserId(userId)).thenReturn(tasklists);

        List<Tasklist> result = findTasklistUseCase.findByUserId(userId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Trabalho");
        assertThat(result.get(1).getName()).isEqualTo("Pessoal");

        verify(findTasklistOutputGateway).findByUserId(userId);
    }
}
