package com.example.demo.repository;

import com.example.demo.entity.Task;
import com.example.demo.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    List<Task> findByDueDateBetweenAndAssigneeIsNotNullAndStatusNotIn(
            LocalDate startDate,
            LocalDate endDate,
            List<TaskStatus> excludedStatuses
    );
}
