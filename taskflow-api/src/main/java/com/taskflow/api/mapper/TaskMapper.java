package com.taskflow.api.mapper;

import com.taskflow.api.dto.ChecklistItemResponse;
import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.ChecklistItemEntity;
import com.taskflow.api.entity.TagEntity;
import com.taskflow.api.entity.TaskEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// Converts task entities to DTOs. Must be called inside a transaction,
// because it reads lazy relationships (skill, tags, checklist).
@Component
public class TaskMapper {

    public TaskResponse toResponse(TaskEntity task) {
        Set<String> tags = new TreeSet<>();   // TreeSet keeps the names sorted, so the output is stable
        for (TagEntity tag : task.getTags()) {
            tags.add(tag.getName());
        }

        List<ChecklistItemResponse> checklist = new ArrayList<>();
        for (ChecklistItemEntity item : task.getChecklist()) {
            checklist.add(toResponse(item));
        }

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
                checklist);
    }

    public ChecklistItemResponse toResponse(ChecklistItemEntity item) {
        return new ChecklistItemResponse(item.getId(), item.getContent(), item.isDone());
    }
}
