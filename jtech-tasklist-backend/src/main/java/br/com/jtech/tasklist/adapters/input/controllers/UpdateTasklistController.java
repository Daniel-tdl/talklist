package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TasklistRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistResponse;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.UpdateTasklistInputGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lists")
@RequiredArgsConstructor
public class UpdateTasklistController {

    private final UpdateTasklistInputGateway updateTasklistInputGateway;

    @PutMapping("/{id}")
    public ResponseEntity<TasklistResponse> update(@PathVariable String id,
                                                   @Valid @RequestBody TasklistRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Tasklist tasklist = Tasklist.of(request);
        tasklist.setId(id);
        tasklist.setUserId(userId);
        Tasklist updated = updateTasklistInputGateway.update(tasklist);
        return ResponseEntity.ok(TasklistResponse.of(updated));
    }
}
