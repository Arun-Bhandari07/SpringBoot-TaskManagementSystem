package com.app.taskmanagement.dtos;

import com.app.taskmanagement.enums.UserRole;

public record UserRequest(
        String name,
        String email,
        String password,
        UserRole role
) {
}
