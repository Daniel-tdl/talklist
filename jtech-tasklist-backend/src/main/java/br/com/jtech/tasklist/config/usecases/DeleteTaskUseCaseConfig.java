package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.DeleteTaskAdapter;
import br.com.jtech.tasklist.adapters.output.FindTaskAdapter;
import br.com.jtech.tasklist.application.core.usecases.DeleteTaskUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeleteTaskUseCaseConfig {

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(FindTaskAdapter findTaskAdapter,
                                               DeleteTaskAdapter deleteTaskAdapter) {
        return new DeleteTaskUseCase(findTaskAdapter, deleteTaskAdapter);
    }
}
