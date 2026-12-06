
package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.entity.TaskPriority;
import com.example.demo.entity.TaskStatus;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ADMIN and MANAGER can create tasks
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }

    // All roles can view and search tasks
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'VIEWER')")
    public List<TaskResponse> getAllTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        return taskService.searchTasks(
                status,
                priority,
                assigneeId,
                projectId,
                keyword,
                sortBy,
                direction
        );
    }

    // ADMIN and MANAGER can update tasks
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return taskService.updateTask(id, request);
    }

    // ADMIN and MANAGER can delete tasks
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    // ADMIN and MANAGER can assign tasks
    @PatchMapping("/{taskId}/assign/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse assignTask(
            @PathVariable Long taskId,
            @PathVariable Long userId) {
        return taskService.assignTask(taskId, userId);
    }

    // ADMIN, MANAGER and DEVELOPER can change task status
    @PatchMapping("/{taskId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')")
    public TaskResponse changeTaskStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status) {
        return taskService.changeTaskStatus(taskId, status);
    }

    // ADMIN and MANAGER can change task priority
    @PatchMapping("/{taskId}/priority")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse changeTaskPriority(
            @PathVariable Long taskId,
            @RequestParam TaskPriority priority) {
        return taskService.changeTaskPriority(taskId, priority);
    }
}
