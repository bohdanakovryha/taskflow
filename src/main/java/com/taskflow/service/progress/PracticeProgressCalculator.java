package com.taskflow.service.progress;

import com.taskflow.model.ChecklistItem;
import com.taskflow.model.PracticeTask;

import java.util.List;

/**
 * Progress of a practice task is just the share of checklist items that are done.
 */
public class PracticeProgressCalculator implements ProgressCalculator<PracticeTask> {

    static final int HOURS_PER_ITEM = 2;

    @Override
    public double progress(PracticeTask task) {
        List<ChecklistItem> checklist = task.getChecklist();
        if (checklist.isEmpty()) {
            return 0.0;
        }
        return (double) countDone(checklist) / checklist.size();
    }

    @Override
    public int estimateHours(PracticeTask task) {
        List<ChecklistItem> checklist = task.getChecklist();
        return (checklist.size() - countDone(checklist)) * HOURS_PER_ITEM;
    }

    private int countDone(List<ChecklistItem> checklist) {
        int done = 0;
        for (ChecklistItem item : checklist) {
            if (item.done()) {
                done++;
            }
        }
        return done;
    }
}
