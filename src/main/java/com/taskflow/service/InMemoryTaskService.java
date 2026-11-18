package com.taskflow.service;

import com.taskflow.exception.DuplicateTaskException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.model.BaseTask;
import com.taskflow.model.Skill;
import com.taskflow.model.Status;
import com.taskflow.model.Tag;
import com.taskflow.repository.Repository;
import com.taskflow.validation.TaskValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Basic CRUD for tasks, kept in memory. Used by the console demo (TaskFlowApp) to show
 * collections, generics and the Repository abstraction without a database.
 * The real, database-backed task logic for the REST API is TaskService.
 */
public class InMemoryTaskService {

    private final Repository<BaseTask, Long> repository;
    private final TaskValidator validator;

    public InMemoryTaskService(Repository<BaseTask, Long> repository, TaskValidator validator) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    // Validates the task and saves it. Throws DuplicateTaskException if a task with this id already exists.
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

    // Validates the task and saves the updated version. Throws TaskNotFoundException if the task does not exist yet.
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
