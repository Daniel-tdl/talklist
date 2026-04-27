package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TasklistRepository;
import br.com.jtech.tasklist.application.ports.output.DeleteTasklistOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteTasklistAdapter implements DeleteTasklistOutputGateway {

    private final TasklistRepository repository;

    @Override
    public void delete(String id) {
        repository.deleteById(UUID.fromString(id));
    }
}
