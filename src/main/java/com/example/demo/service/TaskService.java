
package com.example.demo.service;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.entity.*;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.repository.TaskSpecification;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task();
        updateTaskFields(task, request);

        return mapToResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public List<TaskResponse> searchTasks(
            TaskStatus status,
            TaskPriority priority,
            Long assigneeId,
            Long projectId,
            String keyword,
            String sortBy,
            String direction) {

        List<String> allowedSortFields = List.of(
                "id", "title", "dueDate",
                "createdAt", "updatedAt", "status", "priority"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Sort sort = Sort.by(sortDirection, sortBy);

        Specification<Task> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        specification = specification
                .and(TaskSpecification.hasStatus(status))
                .and(TaskSpecification.hasPriority(priority))
                .and(TaskSpecification.hasAssignee(assigneeId))
                .and(TaskSpecification.hasProject(projectId))
                .and(TaskSpecification.search(keyword));

        return taskRepository.findAll(specification, sort)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TaskResponse getTaskById(Long id) {
        Task task = findTask(id);
        return mapToResponse(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTask(id);
        updateTaskFields(task, request);

        return mapToResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        Task task = findTask(id);
        taskRepository.delete(task);
    }

    public TaskResponse assignTask(Long taskId, Long userId) {
        Task task = findTask(taskId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        task.setAssignee(user);

        return mapToResponse(taskRepository.save(task));
    }

    public TaskResponse changeTaskStatus(Long taskId, TaskStatus status) {
        Task task = findTask(taskId);
        task.setStatus(status);

        return mapToResponse(taskRepository.save(task));
    }

    public TaskResponse changeTaskPriority(Long taskId, TaskPriority priority) {
        Task task = findTask(taskId);
        task.setPriority(priority);

        return mapToResponse(taskRepository.save(task));
    }

    private void updateTaskFields(Task task, TaskRequest request) {

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        User reporter = userRepository.findById(request.getReporterId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reporter not found"));

        User assignee = null;

        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Assignee not found"));
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setProject(project);
        task.setReporter(reporter);
        task.setAssignee(assignee);
        task.setStatus(request.getStatus() != null
                ? request.getStatus() : TaskStatus.TODO);
        task.setPriority(request.getPriority() != null
                ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));
    }

    private TaskResponse mapToResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());

        response.setProjectId(task.getProject().getId());
        response.setProjectName(task.getProject().getName());

        if (task.getAssignee() != null) {
            response.setAssigneeId(task.getAssignee().getId());
            response.setAssigneeName(task.getAssignee().getName());
        }

        response.setReporterId(task.getReporter().getId());
        response.setReporterName(task.getReporter().getName());

        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }
}

