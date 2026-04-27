package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TaskRepository;
import br.com.jtech.tasklist.application.ports.output.DeleteTaskOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteTaskAdapter implements DeleteTaskOutputGateway {

    private final TaskRepository repository;

    @Override
    public void delete(String id) {
        repository.deleteById(UUID.fromString(id));
    }

    @Override
    public void deleteByTasklistId(String tasklistId) {
        repository.deleteByTasklistId(UUID.fromString(tasklistId));
    }
}
