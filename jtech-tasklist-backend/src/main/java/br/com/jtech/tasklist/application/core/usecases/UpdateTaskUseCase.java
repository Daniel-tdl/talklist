package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.UpdateTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UpdateTaskOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class UpdateTaskUseCase implements UpdateTaskInputGateway {

    private final FindTaskOutputGateway findTaskOutputGateway;
    private final UpdateTaskOutputGateway updateTaskOutputGateway;

    public UpdateTaskUseCase(FindTaskOutputGateway findTaskOutputGateway,
                             UpdateTaskOutputGateway updateTaskOutputGateway) {
        this.findTaskOutputGateway = findTaskOutputGateway;
        this.updateTaskOutputGateway = updateTaskOutputGateway;
    }

    @Override
    public Task update(Task task) {
        Task existing = findTaskOutputGateway.findById(task.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!existing.getUserId().equals(task.getUserId())) {
            throw new AccessDeniedException("You do not have permission to update this task");
        }

        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setCompleted(task.getCompleted());
        existing.setTasklistId(task.getTasklistId());
        return updateTaskOutputGateway.update(existing);
    }
}
