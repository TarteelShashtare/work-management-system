package com.example.demo.controller;

import com.example.demo.dto.LabelResponse;
import com.example.demo.service.LabelService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class LabelController {

    private final LabelService labelService;

    public LabelController(LabelService labelService) {
        this.labelService = labelService;
    }

    @GetMapping("/labels")
    public List<LabelResponse> getAllLabels() {
        return labelService.getAllLabels();
    }

    @GetMapping("/tasks/{taskId}/labels")
    public List<LabelResponse> getTaskLabels(@PathVariable Long taskId) {
        return labelService.getTaskLabels(taskId);
    }

    @PutMapping("/tasks/{taskId}/labels")
    public List<LabelResponse> updateTaskLabels(
            @PathVariable Long taskId,
            @RequestBody Set<Long> labelIds) {
        return labelService.updateTaskLabels(taskId, labelIds);
    }
}