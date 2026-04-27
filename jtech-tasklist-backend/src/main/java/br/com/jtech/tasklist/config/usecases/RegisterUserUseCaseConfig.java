package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.adapters.output.CreateUserAdapter;
import br.com.jtech.tasklist.adapters.output.ExistsUserByEmailAdapter;
import br.com.jtech.tasklist.application.core.usecases.RegisterUserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class RegisterUserUseCaseConfig {

    @Bean
    public RegisterUserUseCase registerUserUseCase(CreateUserAdapter createUserAdapter,
                                                   ExistsUserByEmailAdapter existsUserByEmailAdapter,
                                                   PasswordEncoder passwordEncoder) {
        return new RegisterUserUseCase(createUserAdapter, existsUserByEmailAdapter, passwordEncoder);
    }
}
