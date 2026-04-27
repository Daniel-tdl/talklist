package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TaskRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TaskResponse;
import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.UpdateTaskInputGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class UpdateTaskController {

    private final UpdateTaskInputGateway updateTaskInputGateway;

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable String id,
                                               @Valid @RequestBody TaskRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Task task = Task.of(request);
        task.setId(id);
        task.setUserId(userId);
        Task updated = updateTaskInputGateway.update(task);
        return ResponseEntity.ok(TaskResponse.of(updated));
    }
}
