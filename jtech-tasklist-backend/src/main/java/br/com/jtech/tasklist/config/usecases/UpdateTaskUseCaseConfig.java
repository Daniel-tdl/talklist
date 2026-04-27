package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.FindTaskAdapter;
import br.com.jtech.tasklist.adapters.output.UpdateTaskAdapter;
import br.com.jtech.tasklist.application.core.usecases.UpdateTaskUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UpdateTaskUseCaseConfig {

    @Bean
    public UpdateTaskUseCase updateTaskUseCase(FindTaskAdapter findTaskAdapter,
                                               UpdateTaskAdapter updateTaskAdapter) {
        return new UpdateTaskUseCase(findTaskAdapter, updateTaskAdapter);
    }
}
