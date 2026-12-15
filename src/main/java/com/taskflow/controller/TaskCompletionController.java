package com.taskflow.controller;

import com.taskflow.dto.TaskResponse;
import com.taskflow.service.TaskCompletionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Completes a task in one transaction.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskCompletionController {

    private final TaskCompletionService completionService;

    public TaskCompletionController(TaskCompletionService completionService) {
        this.completionService = completionService;
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<TaskResponse> complete(@PathVariable("id") Long id) {
        return ResponseEntity.ok(completionService.complete(id));
    }
}
