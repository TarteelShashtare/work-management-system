package com.example.demo.dto;

import java.util.Map;

public class DashboardResponse {

    private long totalMyTasks;
    private long todo;
    private long inProgress;
    private long inReview;
    private long done;
    private long overdue;

    private long totalProjects;
    private long activeProjects;
    private long completedProjects;

    private Map<String, Long> tasksByPriority;
    private Map<String, Long> tasksByStatus;

    public DashboardResponse(
            long totalMyTasks,
            long todo,
            long inProgress,
            long inReview,
            long done,
            long overdue,
            long totalProjects,
            long activeProjects,
            long completedProjects,
            Map<String, Long> tasksByPriority,
            Map<String, Long> tasksByStatus) {

        this.totalMyTasks = totalMyTasks;
        this.todo = todo;
        this.inProgress = inProgress;
        this.inReview = inReview;
        this.done = done;
        this.overdue = overdue;
        this.totalProjects = totalProjects;
        this.activeProjects = activeProjects;
        this.completedProjects = completedProjects;
        this.tasksByPriority = tasksByPriority;
        this.tasksByStatus = tasksByStatus;
    }

    public long getTotalMyTasks() { return totalMyTasks; }
    public long getTodo() { return todo; }
    public long getInProgress() { return inProgress; }
    public long getInReview() { return inReview; }
    public long getDone() { return done; }
    public long getOverdue() { return overdue; }

    public long getTotalProjects() { return totalProjects; }
    public long getActiveProjects() { return activeProjects; }
    public long getCompletedProjects() { return completedProjects; }

    public Map<String, Long> getTasksByPriority() { return tasksByPriority; }
    public Map<String, Long> getTasksByStatus() { return tasksByStatus; }
}