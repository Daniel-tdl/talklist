package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.DeleteTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.DeleteTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTaskOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class DeleteTaskUseCase implements DeleteTaskInputGateway {

    private final FindTaskOutputGateway findTaskOutputGateway;
    private final DeleteTaskOutputGateway deleteTaskOutputGateway;

    public DeleteTaskUseCase(FindTaskOutputGateway findTaskOutputGateway,
                             DeleteTaskOutputGateway deleteTaskOutputGateway) {
        this.findTaskOutputGateway = findTaskOutputGateway;
        this.deleteTaskOutputGateway = deleteTaskOutputGateway;
    }

    @Override
    public void delete(String id, String userId) {
        Task existing = findTaskOutputGateway.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!existing.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to delete this task");
        }

        deleteTaskOutputGateway.delete(id);
    }
}
