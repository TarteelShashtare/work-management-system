
package com.example.demo.service;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.entity.*;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.TaskSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ActivityService activityService;
    private final NotificationService notificationService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ActivityService activityService,
            NotificationService notificationService) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
        this.notificationService = notificationService;
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task();
        updateTaskFields(task, request);

        Task savedTask = taskRepository.save(task);
        User currentUser = getCurrentUser();

        activityService.logActivity(
                savedTask,
                currentUser,
                "TASK_CREATED",
                currentUser.getName() + " created task #" + savedTask.getId(),
                null,
                savedTask.getTitle()
        );

        notifyAssignee(
                savedTask,
                currentUser,
                "You have been assigned to task: " + savedTask.getTitle(),
                "TASK_ASSIGNED"
        );

        return mapToResponse(savedTask);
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

        TaskStatus oldStatus = task.getStatus();
        TaskPriority oldPriority = task.getPriority();
        User oldAssignee = task.getAssignee();
        String oldTitle = task.getTitle();
        String oldDescription = task.getDescription();
        var oldDueDate = task.getDueDate();

        updateTaskFields(task, request);

        Task savedTask = taskRepository.save(task);
        User currentUser = getCurrentUser();

        if (!Objects.equals(oldStatus, savedTask.getStatus())) {
            activityService.logActivity(
                    savedTask,
                    currentUser,
                    "TASK_STATUS_CHANGED",
                    currentUser.getName() + " changed the status of task #"
                            + savedTask.getId() + " from " + oldStatus
                            + " to " + savedTask.getStatus(),
                    oldStatus != null ? oldStatus.name() : null,
                    savedTask.getStatus().name()
            );

            notifyAssignee(
                    savedTask,
                    currentUser,
                    "The status of your task '" + savedTask.getTitle()
                            + "' has changed to " + savedTask.getStatus(),
                    "TASK_CHANGED"
            );
        }

        if (!Objects.equals(oldPriority, savedTask.getPriority())) {
            activityService.logActivity(
                    savedTask,
                    currentUser,
                    "TASK_PRIORITY_CHANGED",
                    currentUser.getName() + " changed the priority of task #"
                            + savedTask.getId() + " from " + oldPriority
                            + " to " + savedTask.getPriority(),
                    oldPriority != null ? oldPriority.name() : null,
                    savedTask.getPriority().name()
            );

            notifyAssignee(
                    savedTask,
                    currentUser,
                    "The priority of your task '" + savedTask.getTitle()
                            + "' has changed to " + savedTask.getPriority(),
                    "TASK_CHANGED"
            );
        }

        Long oldAssigneeId = oldAssignee != null ? oldAssignee.getId() : null;
        Long newAssigneeId = savedTask.getAssignee() != null
                ? savedTask.getAssignee().getId() : null;

        if (!Objects.equals(oldAssigneeId, newAssigneeId)) {
            activityService.logActivity(
                    savedTask,
                    currentUser,
                    "TASK_ASSIGNED",
                    currentUser.getName() + " changed the assignee of task #"
                            + savedTask.getId() + " to "
                            + (savedTask.getAssignee() != null
                            ? savedTask.getAssignee().getName() : "Nobody"),
                    oldAssignee != null ? oldAssignee.getName() : null,
                    savedTask.getAssignee() != null
                            ? savedTask.getAssignee().getName() : null
            );

            notifyAssignee(
                    savedTask,
                    currentUser,
                    "You have been assigned to task: " + savedTask.getTitle(),
                    "TASK_ASSIGNED"
            );
        }

        boolean otherDetailsChanged =
                !Objects.equals(oldTitle, savedTask.getTitle())
                        || !Objects.equals(oldDescription, savedTask.getDescription())
                        || !Objects.equals(oldDueDate, savedTask.getDueDate());

        if (otherDetailsChanged) {
            notifyAssignee(
                    savedTask,
                    currentUser,
                    "The details of your task '" + savedTask.getTitle()
                            + "' have been updated",
                    "TASK_CHANGED"
            );
        }

        return mapToResponse(savedTask);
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

        User oldAssignee = task.getAssignee();

        if (oldAssignee != null &&
                Objects.equals(oldAssignee.getId(), user.getId())) {
            return mapToResponse(task);
        }

        User currentUser = getCurrentUser();

        task.setAssignee(user);

        Task savedTask = taskRepository.save(task);

        activityService.logActivity(
                savedTask,
                currentUser,
                "TASK_ASSIGNED",
                currentUser.getName() + " assigned task #"
                        + savedTask.getId() + " to " + user.getName(),
                oldAssignee != null ? oldAssignee.getName() : null,
                user.getName()
        );

        notifyAssignee(
                savedTask,
                currentUser,
                "You have been assigned to task: " + savedTask.getTitle(),
                "TASK_ASSIGNED"
        );

        return mapToResponse(savedTask);
    }

    public TaskResponse changeTaskStatus(Long taskId, TaskStatus status) {
        Task task = findTask(taskId);

        TaskStatus oldStatus = task.getStatus();

        if (Objects.equals(oldStatus, status)) {
            return mapToResponse(task);
        }

        User currentUser = getCurrentUser();

        task.setStatus(status);

        Task savedTask = taskRepository.save(task);

        activityService.logActivity(
                savedTask,
                currentUser,
                "TASK_STATUS_CHANGED",
                currentUser.getName() + " changed the status of task #"
                        + savedTask.getId() + " from " + oldStatus
                        + " to " + status,
                oldStatus != null ? oldStatus.name() : null,
                status != null ? status.name() : null
        );

        notifyAssignee(
                savedTask,
                currentUser,
                "The status of your task '" + savedTask.getTitle()
                        + "' has changed to " + status,
                "TASK_CHANGED"
        );

        return mapToResponse(savedTask);
    }

    public TaskResponse changeTaskPriority(Long taskId, TaskPriority priority) {
        Task task = findTask(taskId);

        TaskPriority oldPriority = task.getPriority();

        if (Objects.equals(oldPriority, priority)) {
            return mapToResponse(task);
        }

        User currentUser = getCurrentUser();

        task.setPriority(priority);

        Task savedTask = taskRepository.save(task);

        activityService.logActivity(
                savedTask,
                currentUser,
                "TASK_PRIORITY_CHANGED",
                currentUser.getName() + " changed the priority of task #"
                        + savedTask.getId() + " from " + oldPriority
                        + " to " + priority,
                oldPriority != null ? oldPriority.name() : null,
                priority != null ? priority.name() : null
        );

        notifyAssignee(
                savedTask,
                currentUser,
                "The priority of your task '" + savedTask.getTitle()
                        + "' has changed to " + priority,
                "TASK_CHANGED"
        );

        return mapToResponse(savedTask);
    }

    private void notifyAssignee(
            Task task,
            User currentUser,
            String message,
            String type) {

        User assignee = task.getAssignee();

        if (assignee != null
                && !Objects.equals(assignee.getId(), currentUser.getId())) {

            notificationService.createNotification(
                    assignee,
                    message,
                    type
            );
        }
    }

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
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
