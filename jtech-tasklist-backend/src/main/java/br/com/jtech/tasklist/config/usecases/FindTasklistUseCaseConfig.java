package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.FindTasklistAdapter;
import br.com.jtech.tasklist.application.core.usecases.FindTasklistUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FindTasklistUseCaseConfig {

    @Bean
    public FindTasklistUseCase findTasklistUseCase(FindTasklistAdapter findTasklistAdapter) {
        return new FindTasklistUseCase(findTasklistAdapter);
    }
}
