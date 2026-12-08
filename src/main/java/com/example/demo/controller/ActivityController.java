package com.example.demo.controller;

import com.example.demo.dto.ActivityResponse;
import com.example.demo.service.ActivityService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/tasks/{taskId}/activities")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'VIEWER')")
    public List<ActivityResponse> getTaskActivities(@PathVariable Long taskId) {
        return activityService.getTaskActivities(taskId);
    }

    @GetMapping("/projects/{projectId}/activities")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'VIEWER')")
    public List<ActivityResponse> getProjectActivities(@PathVariable Long projectId) {
        return activityService.getProjectActivities(projectId);
    }
}
