package com.vistula.taskmanager.dto;

import com.vistula.taskmanager.model.Task;

/** What the API sends back for one task. We never return the JPA entity directly. */
public record TaskResponse(
        Long id,
        String title,
        String description,
        boolean completed,
        Long categoryId,
        String categoryName
) {
    public static TaskResponse from(Task task) {
        Long categoryId = task.getCategory() == null ? null : task.getCategory().getId();
        String categoryName = task.getCategory() == null ? null : task.getCategory().getName();
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(),
                task.isCompleted(), categoryId, categoryName);
    }
}
