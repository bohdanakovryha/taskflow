package com.taskflow.core.factory;

import com.taskflow.core.exception.TaskValidationException;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.TaskType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// Immutable description of a task to create, put together with a builder.
// A task has three required fields and many optional ones, so the builder lets callers set only what they need, by name, instead of one long constructor.
public final class TaskSpec {

    private final TaskType type;
    private final String title;
    private final Skill skill;
    private final String description;
    private final Priority priority;
    private final LocalDate dueDate;
    private final Set<String> tags;
    private final int totalChapters;
    private final String source;
    private final List<String> checklist;
    private final String jiraKey;
    private final int storyPoints;

    private TaskSpec(Builder builder) {
        this.type = builder.type;
        this.title = builder.title;
        this.skill = builder.skill;
        this.description = builder.description;
        this.priority = builder.priority;
        this.dueDate = builder.dueDate;
        this.tags = Set.copyOf(builder.tags);
        this.totalChapters = builder.totalChapters;
        this.source = builder.source;
        this.checklist = List.copyOf(builder.checklist);
        this.jiraKey = builder.jiraKey;
        this.storyPoints = builder.storyPoints;
    }

    // Starts building a task with the three required fields.
    public static Builder builder(TaskType type, String title, Skill skill) {
        return new Builder(type, title, skill);
    }

    public TaskType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public Skill getSkill() {
        return skill;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Set<String> getTags() {
        return tags;
    }

    public int getTotalChapters() {
        return totalChapters;
    }

    public String getSource() {
        return source;
    }

    public List<String> getChecklist() {
        return checklist;
    }

    public String getJiraKey() {
        return jiraKey;
    }

    public int getStoryPoints() {
        return storyPoints;
    }

    // Collects the fields step by step and creates an immutable TaskSpec.
    public static final class Builder {

        private final TaskType type;
        private final String title;
        private final Skill skill;
        private String description = "";
        private Priority priority = Priority.MEDIUM;
        private LocalDate dueDate;
        private final Set<String> tags = new LinkedHashSet<>();
        private int totalChapters;
        private String source;
        private final List<String> checklist = new ArrayList<>();
        private String jiraKey;
        private int storyPoints;

        private Builder(TaskType type, String title, Skill skill) {
            this.type = Objects.requireNonNull(type, "type must not be null");
            this.title = Objects.requireNonNull(title, "title must not be null");
            this.skill = Objects.requireNonNull(skill, "skill must not be null");
        }

        public Builder description(String description) {
            this.description = description == null ? "" : description;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = Objects.requireNonNull(priority, "priority must not be null");
            return this;
        }

        public Builder dueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder tag(String tag) {
            this.tags.add(Objects.requireNonNull(tag, "tag must not be null"));
            return this;
        }

        public Builder tags(Collection<String> tags) {
            for (String tag : tags) {
                tag(tag);
            }
            return this;
        }

        // Only for STUDY tasks.
        public Builder chapters(int totalChapters) {
            this.totalChapters = totalChapters;
            return this;
        }

        // Only for STUDY tasks.
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        // Only for PRACTICE tasks.
        public Builder checklistItem(String text) {
            this.checklist.add(Objects.requireNonNull(text, "text must not be null"));
            return this;
        }

        // Only for PROJECT tasks.
        public Builder jira(String jiraKey, int storyPoints) {
            this.jiraKey = jiraKey;
            this.storyPoints = storyPoints;
            return this;
        }

        // Checks that the fields required by the task type are set.
        // Throws TaskValidationException if a required field is missing.
        public TaskSpec build() {
            if (type == TaskType.STUDY && totalChapters <= 0) {
                throw new TaskValidationException("A study task needs chapters(...) greater than 0");
            }
            if (type == TaskType.PROJECT && (jiraKey == null || storyPoints <= 0)) {
                throw new TaskValidationException("A project task needs jira(key, storyPoints)");
            }
            return new TaskSpec(this);
        }
    }
}
