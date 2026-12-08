
package com.example.demo.service;

import com.example.demo.entity.Task;
import com.example.demo.entity.TaskStatus;
import com.example.demo.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DeadlineNotificationScheduler {

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    public DeadlineNotificationScheduler(
            TaskRepository taskRepository,
            NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    // Run every morning at 8:00 AM
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Gaza")
    public void checkUpcomingDeadlines() {

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        List<Task> upcomingTasks =
                taskRepository.findByDueDateBetweenAndAssigneeIsNotNullAndStatusNotIn(
                        today,
                        tomorrow,
                        List.of(TaskStatus.DONE, TaskStatus.CANCELLED)
                );

        for (Task task : upcomingTasks) {
            notificationService.createTaskDeadlineNotification(
                    task.getAssignee(),
                    task.getId(),
                    task.getTitle()
            );
        }
    }

    // Manually run the scheduler for testing
    public void runNowForTesting() {
        checkUpcomingDeadlines();
    }
}
