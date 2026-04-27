package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.DeleteTaskAdapter;
import br.com.jtech.tasklist.adapters.output.DeleteTasklistAdapter;
import br.com.jtech.tasklist.adapters.output.FindTasklistAdapter;
import br.com.jtech.tasklist.application.core.usecases.DeleteTasklistUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeleteTasklistUseCaseConfig {

    @Bean
    public DeleteTasklistUseCase deleteTasklistUseCase(FindTasklistAdapter findTasklistAdapter,
                                                       DeleteTasklistAdapter deleteTasklistAdapter,
                                                       DeleteTaskAdapter deleteTaskAdapter) {
        return new DeleteTasklistUseCase(findTasklistAdapter, deleteTasklistAdapter, deleteTaskAdapter);
    }
}
