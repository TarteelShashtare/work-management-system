
package com.example.demo.service;

import com.example.demo.dto.DashboardResponse;
import com.example.demo.entity.TaskStatus;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public DashboardService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public DashboardResponse getDashboard(Authentication authentication) {

        Long userId = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        long totalMyTasks = taskRepository.countByAssigneeId(userId);
        long todo = taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.TODO);
        long inProgress = taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.IN_PROGRESS);
        long inReview = taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.IN_REVIEW);
        long done = taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.DONE);

        long overdue = taskRepository.countByAssigneeIdAndDueDateBeforeAndStatusNotIn(
                userId,
                LocalDate.now(),
                List.of(TaskStatus.DONE, TaskStatus.CANCELLED)
        );

        long totalProjects = projectRepository.count();
        long activeProjects = projectRepository.countByStatusIgnoreCase("IN_PROGRESS");
        long completedProjects = projectRepository.countByStatusIgnoreCase("COMPLETED");

        Map<String, Long> tasksByPriority = new LinkedHashMap<>();
        for (Object[] row : taskRepository.countTasksByPriority()) {
            tasksByPriority.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        for (Object[] row : taskRepository.countTasksByStatus()) {
            tasksByStatus.put(row[0].toString(), (Long) row[1]);
        }

        return new DashboardResponse(
                totalMyTasks,
                todo,
                inProgress,
                inReview,
                done,
                overdue,
                totalProjects,
                activeProjects,
                completedProjects,
                tasksByPriority,
                tasksByStatus
        );
    }
}
