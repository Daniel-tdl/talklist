package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Task;

import java.util.List;

public interface FindTaskInputGateway {
    List<Task> findByTasklistId(String tasklistId, String userId);
    Task findById(String id, String userId);
}
