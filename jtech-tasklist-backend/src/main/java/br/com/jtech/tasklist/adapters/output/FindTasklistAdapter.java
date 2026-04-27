package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TasklistRepository;
import br.com.jtech.tasklist.adapters.output.repositories.entities.TasklistEntity;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindTasklistAdapter implements FindTasklistOutputGateway {

    private final TasklistRepository repository;

    @Override
    public List<Tasklist> findByUserId(String userId) {
        List<TasklistEntity> entities = repository.findByUserId(UUID.fromString(userId));
        return Tasklist.of(entities);
    }

    @Override
    public Optional<Tasklist> findById(String id) {
        return repository.findById(UUID.fromString(id)).map(Tasklist::of);
    }
}
