package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.CreateTaskAdapter;
import br.com.jtech.tasklist.adapters.output.FindTasklistAdapter;
import br.com.jtech.tasklist.application.core.usecases.CreateTaskUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CreateTaskUseCaseConfig {

    @Bean
    public CreateTaskUseCase createTaskUseCase(CreateTaskAdapter createTaskAdapter,
                                               FindTasklistAdapter findTasklistAdapter) {
        return new CreateTaskUseCase(createTaskAdapter, findTasklistAdapter);
    }
}
