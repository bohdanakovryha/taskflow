package com.taskflow.api.mapper;

import com.taskflow.api.dto.ChecklistItemResponse;
import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.ChecklistItemEntity;
import com.taskflow.api.entity.TagEntity;
import com.taskflow.api.entity.TaskEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

// Converts task entities to DTOs. Must be called inside a transaction,
// because it reads lazy relationships (skill, tags, checklist).
@Component
public class TaskMapper {

    public TaskResponse toResponse(TaskEntity task) {
        Set<String> tags = task.getTags().stream()
                .map(TagEntity::getName)
                .collect(Collectors.toCollection(TreeSet::new));   // sorted, stable output

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getType(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getEstimateHours(),
                task.getSkill().getId(),
                task.getSkill().getName(),
                tags,
                task.getChecklist().stream().map(this::toResponse).toList());
    }

    public ChecklistItemResponse toResponse(ChecklistItemEntity item) {
        return new ChecklistItemResponse(item.getId(), item.getContent(), item.isDone());
    }
}
