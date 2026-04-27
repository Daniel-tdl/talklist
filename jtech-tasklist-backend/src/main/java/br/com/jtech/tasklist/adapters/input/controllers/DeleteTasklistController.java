package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.application.ports.input.DeleteTasklistInputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lists")
@RequiredArgsConstructor
public class DeleteTasklistController {

    private final DeleteTasklistInputGateway deleteTasklistInputGateway;

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        deleteTasklistInputGateway.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
