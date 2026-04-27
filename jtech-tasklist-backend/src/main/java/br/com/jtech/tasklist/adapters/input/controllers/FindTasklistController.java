package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TasklistResponse;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.FindTasklistInputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lists")
@RequiredArgsConstructor
public class FindTasklistController {

    private final FindTasklistInputGateway findTasklistInputGateway;

    @GetMapping
    public ResponseEntity<List<TasklistResponse>> findByUserId() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Tasklist> tasklists = findTasklistInputGateway.findByUserId(userId);
        List<TasklistResponse> responses = tasklists.stream()
                .map(TasklistResponse::of)
                .toList();
        return ResponseEntity.ok(responses);
    }
}
