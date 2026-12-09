package com.vistula.taskmanager.service;

import com.vistula.taskmanager.dto.TaskRequest;
import com.vistula.taskmanager.dto.TaskResponse;
import com.vistula.taskmanager.exception.BadRequestException;
import com.vistula.taskmanager.exception.NotFoundException;
import com.vistula.taskmanager.model.Category;
import com.vistula.taskmanager.model.Task;
import com.vistula.taskmanager.repository.CategoryRepository;
import com.vistula.taskmanager.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for tasks. The controller only deals with HTTP;
 * this class decides what happens with the data.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;

    public TaskService(TaskRepository taskRepository, CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * All tasks, optionally filtered. Every filter is optional (null = no filter).
     * Example: findAll("readme", false, 1L) -> incomplete tasks in category 1 whose title contains "readme".
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(String title, Boolean completed, Long categoryId) {
        return taskRepository.findAll(Sort.by("id")).stream()
                .filter(task -> title == null || task.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(task -> completed == null || task.isCompleted() == completed)
                .filter(task -> categoryId == null
                        || (task.getCategory() != null && task.getCategory().getId().equals(categoryId)))
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id) {
        return TaskResponse.from(getTask(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = new Task(
                request.title().trim(),
                request.description(),
                Boolean.TRUE.equals(request.completed()), // null -> false
                findCategory(request.categoryId()));
        return TaskResponse.from(taskRepository.save(task));
    }

    /** PUT = replace all fields of an existing task. */
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = getTask(id); // 404 if it does not exist
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setCompleted(Boolean.TRUE.equals(request.completed()));
        task.setCategory(findCategory(request.categoryId()));
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new NotFoundException("Task " + id + " not found");
        }
        taskRepository.deleteById(id);
    }

    private Task getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task " + id + " not found"));
    }

    /** The category must exist, otherwise 400 Bad Request (the id itself is checked by @NotNull). */
    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Category " + categoryId + " does not exist"));
    }
}
