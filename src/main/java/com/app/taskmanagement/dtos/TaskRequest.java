package com.app.taskmanagement.dtos;

import com.app.taskmanagement.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TaskRequest(
        @NotBlank String title,
        String description,
        @NotNull TaskStatus status,
        Long userId,
        Long categoryId
) {
}
