package com.taskflow.api.service;

import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.TaskEntity;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.mapper.TaskMapper;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Completes a task: all checklist items become done and the task moves to DONE.
// Both changes happen in one transaction: either both are saved or neither.
@Service
public class TaskCompletionService {

    private final TaskRepository taskRepository;
    private final TaskStatusService statusService;
    private final TaskMapper mapper;

    public TaskCompletionService(TaskRepository taskRepository, TaskStatusService statusService, TaskMapper mapper) {
        this.taskRepository = taskRepository;
        this.statusService = statusService;
        this.mapper = mapper;
    }

    // Throws InvalidTaskStateException if the task is not in review; the checklist changes are rolled back.
    @Transactional
    public TaskResponse complete(Long taskId) {
        TaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        // Step 1: mark every checklist item as done and send the UPDATE statements to the database now
        for (var item : task.getChecklist()) {
            item.setDone(true);
        }
        taskRepository.flush();

        // Step 2: only a task in review may be completed. An exception here makes Spring
        // roll back the whole transaction, including the UPDATE statements from step 1.
        if (!statusService.canMove(task.getStatus(), Status.DONE)) {
            throw new InvalidTaskStateException(task.getStatus(), Status.DONE);
        }
        task.setStatus(Status.DONE);
        return mapper.toResponse(task);
    }
}
