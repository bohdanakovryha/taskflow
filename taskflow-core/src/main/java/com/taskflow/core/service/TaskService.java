package com.taskflow.core.service;

import com.taskflow.core.exception.DuplicateTaskException;
import com.taskflow.core.exception.TaskNotFoundException;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.Tag;
import com.taskflow.core.repository.Repository;
import com.taskflow.core.validation.TaskValidator;

import java.util.List;
import java.util.Objects;

/**
 * Create, read, update and delete operations for tasks.
 * Depends on the {@link Repository} interface, not on a concrete storage.
 */
public class TaskService {

    private final Repository<BaseTask, Long> repository;
    private final TaskValidator validator;

    public TaskService(Repository<BaseTask, Long> repository, TaskValidator validator) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    /**
     * Validates and stores a new task.
     *
     * @throws DuplicateTaskException if a task with the same id already exists
     */
    public BaseTask create(BaseTask task) {
        validator.validate(task);

        if (repository.existsById(task.getId())) {
            throw new DuplicateTaskException(task.getId());
        }

        return repository.save(task);
    }

    /**
     * @throws TaskNotFoundException if there is no task with this id
     */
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

    /**
     * Returns only the tasks of the given subclass, already cast to that type.
     * Example: {@code findByType(StudyTask.class)} returns {@code List<StudyTask>}.
     */
    public <T extends BaseTask> List<T> findByType(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");

        return repository.findAll().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    /**
     * Validates and stores changes of an existing task.
     *
     * @throws TaskNotFoundException if the task does not exist yet
     */
    public BaseTask update(BaseTask task) {
        validator.validate(task);

        if (!repository.existsById(task.getId())) {
            throw new TaskNotFoundException(task.getId());
        }

        return repository.save(task);
    }

    /**
     * @throws TaskNotFoundException if there is no task with this id
     */
    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
