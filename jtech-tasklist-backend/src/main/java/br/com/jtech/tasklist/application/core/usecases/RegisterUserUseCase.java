package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.input.RegisterUserInputGateway;
import br.com.jtech.tasklist.application.ports.output.CreateUserOutputGateway;
import br.com.jtech.tasklist.application.ports.output.ExistsUserByEmailOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.EmailAlreadyExistsException;
import org.springframework.security.crypto.password.PasswordEncoder;

public class RegisterUserUseCase implements RegisterUserInputGateway {

    private final CreateUserOutputGateway createUserOutputGateway;
    private final ExistsUserByEmailOutputGateway existsUserByEmailOutputGateway;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserUseCase(CreateUserOutputGateway createUserOutputGateway,
                               ExistsUserByEmailOutputGateway existsUserByEmailOutputGateway,
                               PasswordEncoder passwordEncoder) {
        this.createUserOutputGateway = createUserOutputGateway;
        this.existsUserByEmailOutputGateway = existsUserByEmailOutputGateway;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {
        if (existsUserByEmailOutputGateway.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return createUserOutputGateway.create(user);
    }
}
