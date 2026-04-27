/*
*  @(#)User.java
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

import br.com.jtech.tasklist.adapters.output.repositories.entities.UserEntity;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
* class User
*
* @author kiro
*/
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String id;
    private String name;
    private String email;
    private String password;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static List<User> of(List<UserEntity> entities) {
        return entities.stream().map(User::of).toList();
    }

    public UserEntity toEntity() {
        return UserEntity.builder()
            .id(getId() != null ? UUID.fromString(getId()) : null)
            .name(getName())
            .email(getEmail())
            .password(getPassword())
            .createdAt(getCreatedAt())
            .updatedAt(getUpdatedAt())
            .build();
    }

    public static User of(UserEntity entity) {
        return User.builder()
            .id(entity.getId().toString())
            .name(entity.getName())
            .email(entity.getEmail())
            .password(entity.getPassword())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }
}
