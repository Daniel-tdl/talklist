/*
*  @(#)TasklistController.java
*
*  Copyright (c) J-Tech Solucoes em Informatica.
*  All Rights Reserved.
*
*  This software is the confidential and proprietary information of J-Tech.
*  ("Confidential Information"). You shall not disclose such Confidential
*  Information and shall use it only in accordance with the terms of the
*  license agreement you entered into with J-Tech.
*
*/
package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TasklistRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistResponse;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.CreateTasklistInputGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* class TasklistController
* 
* user angelo.vicente
*/
@RestController
@RequestMapping("/api/v1/lists")
@RequiredArgsConstructor
public class CreateTasklistController {

    private final CreateTasklistInputGateway createTasklistInputGateway;

    @PostMapping
    public ResponseEntity<TasklistResponse> create(@Valid @RequestBody TasklistRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Tasklist tasklist = Tasklist.of(request);
        tasklist.setUserId(userId);
        Tasklist created = createTasklistInputGateway.create(tasklist);
        return ResponseEntity.status(HttpStatus.CREATED).body(TasklistResponse.of(created));
    }
}
