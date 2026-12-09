package com.vistula.taskmanager.controller;

import com.vistula.taskmanager.repository.TaskRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskStatisticsController {

    private static final String CONTRIBUTOR_STUDENT_ID = "72011";

    private final TaskRepository taskRepository;

    public TaskStatisticsController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public record TaskStatisticsResponse(
            long totalTasks,
            String contributorStudentId
    ) {}

    @GetMapping("/api/tasks/statistics")
    public TaskStatisticsResponse getStatistics() {
        return new TaskStatisticsResponse(taskRepository.count(), CONTRIBUTOR_STUDENT_ID);
    }
}