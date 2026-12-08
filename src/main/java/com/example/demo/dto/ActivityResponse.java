package com.example.demo.dto;

import java.time.LocalDateTime;

public class ActivityResponse {

    private Long id;
    private Long taskId;
    private Long projectId;
    private Long performedById;
    private String performedByName;
    private String action;
    private String description;
    private String oldValue;
    private String newValue;
    private LocalDateTime createdAt;

    public ActivityResponse(Long id, Long taskId, Long projectId,
                            Long performedById, String performedByName,
                            String action, String description,
                            String oldValue, String newValue,
                            LocalDateTime createdAt) {
        this.id = id;
        this.taskId = taskId;
        this.projectId = projectId;
        this.performedById = performedById;
        this.performedByName = performedByName;
        this.action = action;
        this.description = description;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public Long getProjectId() { return projectId; }
    public Long getPerformedById() { return performedById; }
    public String getPerformedByName() { return performedByName; }
    public String getAction() { return action; }
    public String getDescription() { return description; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}