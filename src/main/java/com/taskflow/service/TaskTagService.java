package com.taskflow.service;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.BaseTask;
import com.taskflow.model.Tag;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Creates normalized tags and manages the tags on a task.
 * Names are trimmed and lower-cased, so " Java " and "java" end up being the same tag.
 * Used both by the REST API (as a Spring bean) and by the plain-Java console demo (created with "new").
 */
@Service
public class TaskTagService {

    public static final int MAX_TAG_LENGTH = 50;

    // Throws TaskValidationException if the name is blank or too long.
    public Tag createTag(String name) {
        if (name == null || name.isBlank()) {
            throw new TaskValidationException("Tag name must not be blank");
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > MAX_TAG_LENGTH) {
            throw new TaskValidationException("Tag name must be at most " + MAX_TAG_LENGTH + " characters");
        }
        return new Tag(normalized);
    }

    // Returns true if the tag was added, false if the task already had it.
    public boolean addTag(BaseTask task, String name) {
        Objects.requireNonNull(task, "task must not be null");
        Set<Tag> tags = new HashSet<>(task.getTags());
        boolean added = tags.add(createTag(name));
        task.setTags(tags);
        return added;
    }

    // Returns true if the tag was present and got removed.
    public boolean removeTag(BaseTask task, String name) {
        Objects.requireNonNull(task, "task must not be null");
        Set<Tag> tags = new HashSet<>(task.getTags());
        boolean removed = tags.remove(createTag(name));
        task.setTags(tags);
        return removed;
    }

    public boolean hasTag(BaseTask task, String name) {
        Objects.requireNonNull(task, "task must not be null");
        return task.getTags().contains(createTag(name));
    }
}
