package com.vistula.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * JSON body for POST and PUT /api/tasks.
 * Example: {"title":"Write README","description":"","completed":false,"categoryId":1}
 * If validation fails, the GlobalExceptionHandler returns 400 Bad Request.
 */
public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must be at most 200 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        Boolean completed,

        // Every task belongs to exactly one category (tasks.category_id is NOT NULL in the database)
        @NotNull(message = "categoryId is required")
        Long categoryId
) {
}
