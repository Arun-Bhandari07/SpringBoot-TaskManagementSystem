package com.app.taskmanagement.dtos;

public record AuthRequest(
        String email,
        String password
) {
}
