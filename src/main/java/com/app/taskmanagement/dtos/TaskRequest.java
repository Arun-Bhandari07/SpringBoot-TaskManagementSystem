package com.app.taskmanagement.dtos;

import com.app.taskmanagement.enums.TaskStatus;

public record TaskRequest(
        String title,
        String description,
        TaskStatus status,
        Long userId,
        Long categoryId
) {
}
