package com.vistula.taskmanager.controller;

import com.vistula.taskmanager.dto.TaskRequest;
import com.vistula.taskmanager.dto.TaskResponse;
import com.vistula.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for tasks. Every method returns JSON.
 *
 * GET    /api/tasks                 200  all tasks (optional filters: ?title= &completed= &categoryId=)
 * GET    /api/tasks/{id}            200  one task, 404 if missing
 * POST   /api/tasks                 201  create, 400 if invalid
 * PUT    /api/tasks/{id}            200  replace, 400 if invalid, 404 if missing
 * DELETE /api/tasks/{id}            204  delete, 404 if missing
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> getAll(@RequestParam(required = false) String title,
                                     @RequestParam(required = false) Boolean completed,
                                     @RequestParam(required = false) Long categoryId) {
        return taskService.findAll(title, completed, categoryId);
    }

    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable Long id) {
        return taskService.findById(id);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        TaskResponse created = taskService.create(request);
        // 201 Created + Location header pointing to the new resource
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
