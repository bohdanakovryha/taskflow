package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequest;
import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.ChecklistItemEntity;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.entity.TagEntity;
import com.taskflow.api.entity.TaskEntity;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.mapper.TaskMapper;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TagRepository;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;
import com.taskflow.core.service.TaskTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Business logic for tasks. Reuses the workflow rules and tag normalization from taskflow-core.
@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final SkillRepository skillRepository;
    private final TagRepository tagRepository;
    private final TaskMapper mapper;
    private final TaskStatusService statusService;
    private final TaskTagService tagService;

    public TaskService(TaskRepository taskRepository,
                        SkillRepository skillRepository,
                        TagRepository tagRepository,
                        TaskMapper mapper,
                        TaskStatusService statusService,
                        TaskTagService tagService) {
        this.taskRepository = taskRepository;
        this.skillRepository = skillRepository;
        this.tagRepository = tagRepository;
        this.mapper = mapper;
        this.statusService = statusService;
        this.tagService = tagService;
    }

    // Returns tasks, optionally filtered by status and / or skill.
    public List<TaskResponse> findAll(Status status, Long skillId) {
        List<TaskEntity> tasks;
        if (status != null && skillId != null) {
            tasks = taskRepository.findByStatusAndSkillId(status, skillId);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else if (skillId != null) {
            tasks = taskRepository.findBySkillId(skillId);
        } else {
            tasks = taskRepository.findAll();
        }

        List<TaskResponse> result = new ArrayList<>();
        for (TaskEntity task : tasks) {
            result.add(mapper.toResponse(task));
        }
        return result;
    }

    public TaskResponse getById(Long id) {
        return mapper.toResponse(findTask(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        TaskEntity task = new TaskEntity(request.title(), request.type(), findSkill(request.skillId()));
        applyRequest(task, request);
        return mapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        TaskEntity task = findTask(id);
        task.setTitle(request.title());
        task.setType(request.type());
        task.setSkill(findSkill(request.skillId()));
        applyRequest(task, request);
        return mapper.toResponse(task);
    }

    @Transactional
    public void delete(Long id) {
        taskRepository.delete(findTask(id));
    }

    // Moves the task to another status following the workflow from taskflow-core.
    // Throws InvalidTaskStateException if the transition is not allowed.
    @Transactional
    public TaskResponse changeStatus(Long id, Status next) {
        TaskEntity task = findTask(id);
        if (!statusService.canMove(task.getStatus(), next)) {
            throw new InvalidTaskStateException(task.getStatus(), next);
        }
        task.setStatus(next);
        return mapper.toResponse(task);
    }

    @Transactional
    public TaskResponse addChecklistItem(Long taskId, String content) {
        TaskEntity task = findTask(taskId);
        task.addChecklistItem(content);
        taskRepository.flush();   // assigns the id of the new item before it is returned
        return mapper.toResponse(task);
    }

    @Transactional
    public TaskResponse completeChecklistItem(Long taskId, Long itemId) {
        TaskEntity task = findTask(taskId);
        ChecklistItemEntity item = findChecklistItem(task, itemId);
        item.setDone(true);
        return mapper.toResponse(task);
    }

    private ChecklistItemEntity findChecklistItem(TaskEntity task, Long itemId) {
        for (ChecklistItemEntity item : task.getChecklist()) {
            if (item.getId().equals(itemId)) {
                return item;
            }
        }
        throw new ResourceNotFoundException("Checklist item", itemId);
    }

    private void applyRequest(TaskEntity task, TaskRequest request) {
        task.setDescription(request.description());
        task.setPriority(request.priority() != null ? request.priority() : Priority.MEDIUM);
        task.setDueDate(request.dueDate());
        task.setEstimateHours(request.estimateHours());
        task.setTags(resolveTags(request.tags()));
    }

    // Normalizes tag names with the core TaskTagService and reuses existing tags,
    // creating only the missing ones.
    private Set<TagEntity> resolveTags(Set<String> names) {
        if (names == null) {
            return Set.of();
        }

        // LinkedHashSet so a normalized name that appears twice in the request is only kept once.
        Set<String> normalizedNames = new LinkedHashSet<>();
        for (String name : names) {
            normalizedNames.add(tagService.createTag(name).name());
        }

        Set<TagEntity> tags = new LinkedHashSet<>();
        for (String name : normalizedNames) {
            TagEntity tag = tagRepository.findByName(name)
                    .orElseGet(() -> tagRepository.save(new TagEntity(name)));
            tags.add(tag);
        }
        return tags;
    }

    private TaskEntity findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private SkillEntity findSkill(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", id));
    }
}
