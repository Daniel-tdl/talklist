package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.FindTaskAdapter;
import br.com.jtech.tasklist.application.core.usecases.FindTaskUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FindTaskUseCaseConfig {

    @Bean
    public FindTaskUseCase findTaskUseCase(FindTaskAdapter findTaskAdapter) {
        return new FindTaskUseCase(findTaskAdapter);
    }
}
