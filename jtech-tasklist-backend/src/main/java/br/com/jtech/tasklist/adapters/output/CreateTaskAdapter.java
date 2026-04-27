package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TaskRepository;
import br.com.jtech.tasklist.adapters.output.repositories.entities.TaskEntity;
import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.CreateTaskOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreateTaskAdapter implements CreateTaskOutputGateway {

    private final TaskRepository repository;

    @Override
    public Task create(Task task) {
        TaskEntity entity = task.toEntity();
        TaskEntity saved = repository.save(entity);
        return Task.of(saved);
    }
}
