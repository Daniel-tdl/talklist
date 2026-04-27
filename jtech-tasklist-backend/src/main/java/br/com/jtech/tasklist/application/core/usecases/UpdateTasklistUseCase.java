package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.UpdateTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UpdateTasklistOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class UpdateTasklistUseCase implements UpdateTasklistInputGateway {

    private final FindTasklistOutputGateway findTasklistOutputGateway;
    private final UpdateTasklistOutputGateway updateTasklistOutputGateway;

    public UpdateTasklistUseCase(FindTasklistOutputGateway findTasklistOutputGateway,
                                 UpdateTasklistOutputGateway updateTasklistOutputGateway) {
        this.findTasklistOutputGateway = findTasklistOutputGateway;
        this.updateTasklistOutputGateway = updateTasklistOutputGateway;
    }

    @Override
    public Tasklist update(Tasklist tasklist) {
        Tasklist existing = findTasklistOutputGateway.findById(tasklist.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));

        if (!existing.getUserId().equals(tasklist.getUserId())) {
            throw new AccessDeniedException("You do not have permission to update this tasklist");
        }

        existing.setName(tasklist.getName());
        return updateTasklistOutputGateway.update(existing);
    }
}
