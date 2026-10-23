package com.taskflow.api.dto;

import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.TaskType;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskType type,
        Status status,
        Priority priority,
        LocalDate dueDate,
        Integer estimateHours,
        Long skillId,
        String skillName,
        Set<String> tags,
        List<ChecklistItemResponse> checklist) {
}
