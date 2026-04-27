package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.CreateTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.CreateTaskOutputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.AccessDeniedException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class CreateTaskUseCase implements CreateTaskInputGateway {

    private final CreateTaskOutputGateway createTaskOutputGateway;
    private final FindTasklistOutputGateway findTasklistOutputGateway;

    public CreateTaskUseCase(CreateTaskOutputGateway createTaskOutputGateway,
                             FindTasklistOutputGateway findTasklistOutputGateway) {
        this.createTaskOutputGateway = createTaskOutputGateway;
        this.findTasklistOutputGateway = findTasklistOutputGateway;
    }

    @Override
    public Task create(Task task) {
        Tasklist tasklist = findTasklistOutputGateway.findById(task.getTasklistId())
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));

        if (!tasklist.getUserId().equals(task.getUserId())) {
            throw new AccessDeniedException("You do not have permission to add tasks to this list");
        }

        return createTaskOutputGateway.create(task);
    }
}
