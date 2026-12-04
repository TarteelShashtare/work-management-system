
package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.entity.TaskPriority;
import com.example.demo.entity.TaskStatus;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }


    @GetMapping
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

    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return taskService.updateTask(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @PatchMapping("/{taskId}/assign/{userId}")
    public TaskResponse assignTask(
            @PathVariable Long taskId,
            @PathVariable Long userId) {
        return taskService.assignTask(taskId, userId);
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse changeTaskStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status) {
        return taskService.changeTaskStatus(taskId, status);
    }

    @PatchMapping("/{taskId}/priority")
    public TaskResponse changeTaskPriority(
            @PathVariable Long taskId,
            @RequestParam TaskPriority priority) {
        return taskService.changeTaskPriority(taskId, priority);
    }
}
