package com.taskflow.core.service;

import com.taskflow.core.exception.DuplicateTaskException;
import com.taskflow.core.exception.TaskNotFoundException;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.Tag;
import com.taskflow.core.repository.Repository;
import com.taskflow.core.validation.TaskValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Basic CRUD for tasks. Works with the Repository interface, not a concrete storage,
// so we can swap in-memory storage for a database later without changing this class.
public class TaskService {

    private final Repository<BaseTask, Long> repository;
    private final TaskValidator validator;

    public TaskService(Repository<BaseTask, Long> repository, TaskValidator validator) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    // Validates the task and saves it.
    // Throws DuplicateTaskException if a task with this id already exists.
    public BaseTask create(BaseTask task) {
        validator.validate(task);

        if (repository.existsById(task.getId())) {
            throw new DuplicateTaskException(task.getId());
        }

        return repository.save(task);
    }

    // Throws TaskNotFoundException if there is no task with this id.
    public BaseTask getById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<BaseTask> findAll() {
        return repository.findAll();
    }

    public List<BaseTask> findBySkill(Skill skill) {
        return repository.findAll(task -> task.getSkill().equals(skill));
    }

    public List<BaseTask> findByStatus(Status status) {
        return repository.findAll(task -> task.getStatus() == status);
    }

    public List<BaseTask> findByTag(Tag tag) {
        return repository.findAll(task -> task.getTags().contains(tag));
    }

    // Returns only the tasks of the given subclass, already cast to that type.
    // Example: findByType(StudyTask.class) returns List<StudyTask>.
    public <T extends BaseTask> List<T> findByType(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");

        List<T> result = new ArrayList<>();
        for (BaseTask task : repository.findAll()) {
            if (type.isInstance(task)) {
                result.add(type.cast(task));
            }
        }
        return result;
    }

    // Validates the task and saves the updated version.
    // Throws TaskNotFoundException if the task does not exist yet.
    public BaseTask update(BaseTask task) {
        validator.validate(task);

        if (!repository.existsById(task.getId())) {
            throw new TaskNotFoundException(task.getId());
        }

        return repository.save(task);
    }

    // Throws TaskNotFoundException if there is no task with this id.
    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
