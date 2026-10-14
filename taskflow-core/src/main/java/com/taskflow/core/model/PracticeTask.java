package com.taskflow.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// A hands-on task that has its own checklist of steps, like "do 10 coding exercises".
public final class PracticeTask extends BaseTask {

    private List<ChecklistItem> checklist;

    public PracticeTask(Long id, String title, Skill skill, Priority priority) {
        super(id, title, skill, priority);
        this.checklist = new ArrayList<>();
    }

    @Override
    public TaskType getType() {
        return TaskType.PRACTICE;
    }

    // Returns a copy of the checklist so nobody can change it from outside.
    public List<ChecklistItem> getChecklist() {
        return List.copyOf(checklist);
    }

    // Replaces the checklist. We copy the list so later changes to the
    // original list passed here don't affect this task.
    public void setChecklist(List<ChecklistItem> checklist) {
        this.checklist = new ArrayList<>(Objects.requireNonNull(checklist, "checklist must not be null"));
    }
}
