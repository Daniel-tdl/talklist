package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.DeleteTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.DeleteTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.DeleteTasklistOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class DeleteTasklistUseCase implements DeleteTasklistInputGateway {

    private final FindTasklistOutputGateway findTasklistOutputGateway;
    private final DeleteTasklistOutputGateway deleteTasklistOutputGateway;
    private final DeleteTaskOutputGateway deleteTaskOutputGateway;

    public DeleteTasklistUseCase(FindTasklistOutputGateway findTasklistOutputGateway,
                                 DeleteTasklistOutputGateway deleteTasklistOutputGateway,
                                 DeleteTaskOutputGateway deleteTaskOutputGateway) {
        this.findTasklistOutputGateway = findTasklistOutputGateway;
        this.deleteTasklistOutputGateway = deleteTasklistOutputGateway;
        this.deleteTaskOutputGateway = deleteTaskOutputGateway;
    }

    @Override
    public void delete(String id, String userId) {
        Tasklist existing = findTasklistOutputGateway.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));

        if (!existing.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to delete this tasklist");
        }

        deleteTaskOutputGateway.deleteByTasklistId(id);
        deleteTasklistOutputGateway.delete(id);
    }
}
