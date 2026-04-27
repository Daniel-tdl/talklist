package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TaskResponse;
import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.FindTaskInputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class FindTaskController {

    private final FindTaskInputGateway findTaskInputGateway;

    @GetMapping
    public ResponseEntity<List<TaskResponse>> findByTasklistId(@RequestParam("listId") String listId) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Task> tasks = findTaskInputGateway.findByTasklistId(listId, userId);
        return ResponseEntity.ok(TaskResponse.of(tasks));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> findById(@PathVariable String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Task task = findTaskInputGateway.findById(id, userId);
        return ResponseEntity.ok(TaskResponse.of(task));
    }
}
