package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TasklistRepository;
import br.com.jtech.tasklist.adapters.output.repositories.entities.TasklistEntity;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.UpdateTasklistOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateTasklistAdapter implements UpdateTasklistOutputGateway {

    private final TasklistRepository repository;

    @Override
    public Tasklist update(Tasklist tasklist) {
        TasklistEntity entity = tasklist.toEntity();
        TasklistEntity saved = repository.save(entity);
        return Tasklist.of(saved);
    }
}
