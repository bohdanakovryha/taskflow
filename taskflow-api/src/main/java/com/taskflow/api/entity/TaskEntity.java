package com.taskflow.api.entity;

import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.TaskType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// A row of the task table with all its relationships:
// - many tasks belong to one skill (@ManyToOne);
// - tasks and tags are many-to-many through task_tag (@ManyToMany);
// - a task owns its checklist items (@OneToMany with cascade and orphan removal).
// Status, type and priority reuse the enums of taskflow-core.
@Entity
@Table(name = "task")
public class TaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    // Stored as text ('STUDY', ...). JdbcTypeCode keeps the column type VARCHAR, as in the Flyway migration;
    // without it Hibernate 6 may expect a native ENUM column on some databases and fail validation.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Status status = Status.TODO;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "estimate_hours")
    private Integer estimateHours;

    // LAZY: the skill is loaded from the database only when it is actually used.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private SkillEntity skill;

    @ManyToMany
    @JoinTable(name = "task_tag",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<TagEntity> tags = new HashSet<>();

    // CascadeType.ALL: items are saved and deleted together with the task.
    // orphanRemoval: an item removed from this list is deleted from the database.
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ChecklistItemEntity> checklist = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Optimistic locking: if two requests change the same task at once,
    // the second one fails instead of silently overwriting the first one.
    @Version
    private Long version;

    // Required by JPA.
    protected TaskEntity() {
    }

    public TaskEntity(String title, TaskType type, SkillEntity skill) {
        this.title = title;
        this.type = type;
        this.skill = skill;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ---------- relationship helpers: keep both sides of a relationship in sync ----------

    // Adds a new item to the end of the checklist and links it to this task.
    public ChecklistItemEntity addChecklistItem(String content) {
        int highestOrder = -1;
        for (ChecklistItemEntity existing : checklist) {
            highestOrder = Math.max(highestOrder, existing.getSortOrder());
        }
        int nextOrder = highestOrder + 1;

        ChecklistItemEntity item = new ChecklistItemEntity(this, content, nextOrder);
        checklist.add(item);
        return item;
    }

    // Removes the item; thanks to orphanRemoval it is also deleted from the database.
    public void removeChecklistItem(ChecklistItemEntity item) {
        checklist.remove(item);
    }

    // Replaces all tags of the task.
    public void setTags(Set<TagEntity> newTags) {
        tags.clear();
        tags.addAll(newTags);
    }

    // ---------- getters and setters ----------

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskType getType() {
        return type;
    }

    public void setType(TaskType type) {
        this.type = type;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getEstimateHours() {
        return estimateHours;
    }

    public void setEstimateHours(Integer estimateHours) {
        this.estimateHours = estimateHours;
    }

    public SkillEntity getSkill() {
        return skill;
    }

    public void setSkill(SkillEntity skill) {
        this.skill = skill;
    }

    public Set<TagEntity> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    public List<ChecklistItemEntity> getChecklist() {
        return Collections.unmodifiableList(checklist);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaskEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "TaskEntity{id=" + id + ", title='" + title + "', status=" + status + "}";
    }
}
