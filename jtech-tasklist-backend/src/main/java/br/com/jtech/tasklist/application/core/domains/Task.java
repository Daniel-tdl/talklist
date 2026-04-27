/*
*  @(#)Task.java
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
package br.com.jtech.tasklist.application.core.domains;

import br.com.jtech.tasklist.adapters.input.protocols.TaskRequest;
import br.com.jtech.tasklist.adapters.output.repositories.entities.TaskEntity;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
* class Task
*
* @author kiro
*/
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    private String id;
    private String title;
    private String description;
    private Boolean completed;
    private String tasklistId;
    private String userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static List<Task> of(List<TaskEntity> entities) {
        return entities.stream().map(Task::of).toList();
    }

    public TaskEntity toEntity() {
        return TaskEntity.builder()
            .id(getId() != null ? UUID.fromString(getId()) : null)
            .title(getTitle())
            .description(getDescription())
            .completed(getCompleted() != null ? getCompleted() : false)
            .tasklistId(getTasklistId() != null ? UUID.fromString(getTasklistId()) : null)
            .userId(getUserId() != null ? UUID.fromString(getUserId()) : null)
            .createdAt(getCreatedAt())
            .updatedAt(getUpdatedAt())
            .build();
    }

    public static Task of(TaskEntity entity) {
        return Task.builder()
            .id(entity.getId().toString())
            .title(entity.getTitle())
            .description(entity.getDescription())
            .completed(entity.getCompleted())
            .tasklistId(entity.getTasklistId() != null ? entity.getTasklistId().toString() : null)
            .userId(entity.getUserId() != null ? entity.getUserId().toString() : null)
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public static Task of(TaskRequest request) {
        return Task.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .completed(request.getCompleted())
            .tasklistId(request.getTasklistId())
            .build();
    }
}
