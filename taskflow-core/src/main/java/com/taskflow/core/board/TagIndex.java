package com.taskflow.core.board;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Tag;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// Keeps a map from tag to task ids, so we can find tasks by tag fast
// instead of looping through every task each time.
// Important: call remove(task) before changing a task's tags, then add(task) again after.
public class TagIndex {

    private final Map<Tag, Set<Long>> index = new HashMap<>();

    public void add(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        for (Tag tag : task.getTags()) {
            index.computeIfAbsent(tag, key -> new HashSet<>()).add(task.getId());
        }
    }

    public void remove(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        for (Tag tag : task.getTags()) {
            Set<Long> ids = index.get(tag);
            if (ids != null) {
                ids.remove(task.getId());
                if (ids.isEmpty()) {
                    index.remove(tag);
                }
            }
        }
    }

    // Ids of tasks that have this tag.
    public Set<Long> findTaskIds(Tag tag) {
        return Set.copyOf(index.getOrDefault(tag, Set.of()));
    }

    // Ids of tasks that have all of the given tags at once.
    public Set<Long> findTaskIdsWithAllTags(Collection<Tag> tags) {
        Objects.requireNonNull(tags, "tags must not be null");
        if (tags.isEmpty()) {
            return Set.of();
        }

        Set<Long> result = null;
        for (Tag tag : tags) {
            Set<Long> ids = index.getOrDefault(tag, Set.of());
            if (result == null) {
                result = new HashSet<>(ids);
            } else {
                result.retainAll(ids);
            }
        }
        return Set.copyOf(result);
    }

    public Set<Tag> allTags() {
        return Set.copyOf(index.keySet());
    }
}
