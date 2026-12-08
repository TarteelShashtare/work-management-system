package com.example.demo.service;

import com.example.demo.dto.ActivityResponse;
import com.example.demo.entity.Activity;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.ActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public void logActivity(Task task, User performedBy,
                            String action, String description,
                            String oldValue, String newValue) {

        Activity activity = new Activity();
        activity.setTask(task);
        activity.setProject(task.getProject());
        activity.setPerformedBy(performedBy);
        activity.setAction(action);
        activity.setDescription(description);
        activity.setOldValue(oldValue);
        activity.setNewValue(newValue);

        activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> getTaskActivities(Long taskId) {
        return activityRepository.findByTaskIdOrderByCreatedAtDesc(taskId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> getProjectActivities(Long projectId) {
        return activityRepository.findByProjectIdOrderByCreatedAtDesc(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ActivityResponse mapToResponse(Activity activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getTask().getId(),
                activity.getProject().getId(),
                activity.getPerformedBy().getId(),
                activity.getPerformedBy().getName(),
                activity.getAction(),
                activity.getDescription(),
                activity.getOldValue(),
                activity.getNewValue(),
                activity.getCreatedAt()
        );
    }
}
