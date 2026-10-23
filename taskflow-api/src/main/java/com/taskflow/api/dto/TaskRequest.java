package com.taskflow.api.dto;

import com.taskflow.core.model.Priority;
import com.taskflow.core.model.TaskType;

import java.time.LocalDate;
import java.util.Set;

// Body of POST and PUT requests for tasks.
public record TaskRequest(
        String title,
        String description,
        TaskType type,
        Priority priority,
        LocalDate dueDate,
        Integer estimateHours,
        Long skillId,
        Set<String> tags) {
}
