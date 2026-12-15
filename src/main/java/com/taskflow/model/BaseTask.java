package com.taskflow.model;

import com.taskflow.repository.Identifiable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Common fields shared by every task type (study, practice, project).
 * This class only holds data - the business rules live in the service and validation packages.
 */
public abstract class BaseTask implements Identifiable<Long> {

    private final Long id;
    private String title;
    private String description;
    private final Skill skill;
    private Priority priority;
    private LocalDate dueDate;
    private Status status;
    private Set<Tag> tags;
    private final LocalDateTime createdAt;

    protected BaseTask(Long id, String title, Skill skill, Priority priority) {
        if (id == null) {
            throw new NullPointerException("id must not be null");
        }
        if (title == null) {
            throw new NullPointerException("title must not be null");
        }
        if (skill == null) {
            throw new NullPointerException("skill must not be null");
        }
        if (priority == null) {
            throw new NullPointerException("priority must not be null");
        }
        this.id = id;
        this.title = title;
        this.skill = skill;
        this.priority = priority;
        this.description = "";
        this.status = Status.TODO;
        this.tags = new HashSet<>();
        this.createdAt = LocalDateTime.now();
    }

    public abstract TaskType getType();

    @Override
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null) {
            throw new NullPointerException("title must not be null");
        }
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Skill getSkill() {
        return skill;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        if (priority == null) {
            throw new NullPointerException("priority must not be null");
        }
        this.priority = priority;
    }

    // Returns null if the task has no deadline set.
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        if (status == null) {
            throw new NullPointerException("status must not be null");
        }
        this.status = status;
    }

    public Set<Tag> getTags() {
        return Set.copyOf(tags);
    }

    public void setTags(Set<Tag> tags) {
        if (tags == null) {
            throw new NullPointerException("tags must not be null");
        }
        this.tags = new HashSet<>(tags);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Two tasks are the same if they are the same subclass and have the same id.
    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id.equals(((BaseTask) o).id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "%s{id=%d, title='%s', status=%s}"
                .formatted(getClass().getSimpleName(), id, title, status);
    }
}
