package com.app.taskmanagement.dtos;

import com.app.taskmanagement.entities.User;
import com.app.taskmanagement.enums.UserRole;

public record UserResponse(
        Long id,
        String name,
        String email,
        UserRole role
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
