package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TaskRepository;
import br.com.jtech.tasklist.adapters.output.repositories.entities.TaskEntity;
import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindTaskAdapter implements FindTaskOutputGateway {

    private final TaskRepository repository;

    @Override
    public List<Task> findByTasklistId(String tasklistId, String userId) {
        List<TaskEntity> entities = repository.findByTasklistIdAndUserId(
                UUID.fromString(tasklistId), UUID.fromString(userId));
        return Task.of(entities);
    }

    @Override
    public Optional<Task> findById(String id) {
        return repository.findById(UUID.fromString(id)).map(Task::of);
    }
}
