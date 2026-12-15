package com.taskflow.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A hands-on task that has its own checklist of steps, like "do 10 coding exercises".
 */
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

    public List<ChecklistItem> getChecklist() {
        return List.copyOf(checklist);
    }

    public void setChecklist(List<ChecklistItem> checklist) {
        this.checklist = new ArrayList<>(checklist);
    }
}
