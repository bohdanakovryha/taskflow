package com.taskflow.api.controller;

import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.service.TaskCompletionService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Completes a task in one transaction.
@RestController
@RequestMapping("/api/tasks")
public class TaskCompletionController {

    private final TaskCompletionService completionService;

    public TaskCompletionController(TaskCompletionService completionService) {
        this.completionService = completionService;
    }

    @PostMapping("/{id}/complete")
    public TaskResponse complete(@PathVariable("id") Long id) {
        return completionService.complete(id);
    }
}
