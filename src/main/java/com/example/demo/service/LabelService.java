package com.example.demo.service;

import com.example.demo.dto.LabelResponse;
import com.example.demo.entity.Label;
import com.example.demo.entity.Task;
import com.example.demo.repository.LabelRepository;
import com.example.demo.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LabelService {

    private final LabelRepository labelRepository;
    private final TaskRepository taskRepository;

    public LabelService(LabelRepository labelRepository,
                        TaskRepository taskRepository) {
        this.labelRepository = labelRepository;
        this.taskRepository = taskRepository;
    }

    public List<LabelResponse> getAllLabels() {
        return labelRepository.findAll()
                .stream()
                .map(label -> new LabelResponse(label.getId(), label.getName()))
                .toList();
    }

    public List<LabelResponse> getTaskLabels(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));

        return task.getLabels()
                .stream()
                .map(label -> new LabelResponse(label.getId(), label.getName()))
                .toList();
    }

    public List<LabelResponse> updateTaskLabels(Long taskId, Set<Long> labelIds) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));

        List<Label> labels = labelRepository.findAllById(labelIds);

        if (labels.size() != labelIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "One or more labels do not exist");
        }

        task.setLabels(labels.stream().collect(Collectors.toSet()));

        taskRepository.save(task);

        return task.getLabels()
                .stream()
                .map(label -> new LabelResponse(label.getId(), label.getName()))
                .toList();
    }
}