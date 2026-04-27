package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.FindTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.List;

public class FindTaskUseCase implements FindTaskInputGateway {

    private final FindTaskOutputGateway findTaskOutputGateway;

    public FindTaskUseCase(FindTaskOutputGateway findTaskOutputGateway) {
        this.findTaskOutputGateway = findTaskOutputGateway;
    }

    @Override
    public List<Task> findByTasklistId(String tasklistId, String userId) {
        return findTaskOutputGateway.findByTasklistId(tasklistId, userId);
    }

    @Override
    public Task findById(String id, String userId) {
        Task task = findTaskOutputGateway.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to access this task");
        }

        return task;
    }
}
