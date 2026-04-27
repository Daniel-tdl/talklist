package br.com.jtech.tasklist.application.ports.output;

import br.com.jtech.tasklist.application.core.domains.Task;

import java.util.List;
import java.util.Optional;

public interface FindTaskOutputGateway {
    List<Task> findByTasklistId(String tasklistId, String userId);
    Optional<Task> findById(String id);
}
