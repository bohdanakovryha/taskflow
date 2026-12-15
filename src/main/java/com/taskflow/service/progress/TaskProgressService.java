package com.taskflow.service.progress;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.BaseTask;
import com.taskflow.model.ChecklistItem;
import com.taskflow.model.PracticeTask;
import com.taskflow.model.ProjectTask;
import com.taskflow.model.StudyTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entry point for progress: picks the right ProgressCalculator for any task
 * and records progress updates (chapters read, checklist items done).
 */
public class TaskProgressService {

    private final ProgressCalculator<StudyTask> studyCalculator;
    private final ProgressCalculator<PracticeTask> practiceCalculator;
    private final ProgressCalculator<ProjectTask> projectCalculator;

    public TaskProgressService() {
        this(new StudyProgressCalculator(), new PracticeProgressCalculator(), new ProjectProgressCalculator());
    }

    public TaskProgressService(ProgressCalculator<StudyTask> studyCalculator,
                               ProgressCalculator<PracticeTask> practiceCalculator,
                               ProgressCalculator<ProjectTask> projectCalculator) {
        this.studyCalculator = studyCalculator;
        this.practiceCalculator = practiceCalculator;
        this.projectCalculator = projectCalculator;
    }

    public double progress(BaseTask task) {
        return switch (task) {
            case StudyTask study -> studyCalculator.progress(study);
            case PracticeTask practice -> practiceCalculator.progress(practice);
            case ProjectTask project -> projectCalculator.progress(project);
            default -> throw new IllegalStateException("Unknown task type: " + task.getClass());
        };
    }

    public int estimateHours(BaseTask task) {
        return switch (task) {
            case StudyTask study -> studyCalculator.estimateHours(study);
            case PracticeTask practice -> practiceCalculator.estimateHours(practice);
            case ProjectTask project -> projectCalculator.estimateHours(project);
            default -> throw new IllegalStateException("Unknown task type: " + task.getClass());
        };
    }

    // Marks one more chapter as read. Throws TaskValidationException if all chapters are already read.
    public void readChapter(StudyTask task) {
        if (task.getChaptersRead() >= task.getTotalChapters()) {
            throw new TaskValidationException(
                    "All " + task.getTotalChapters() + " chapters are already read");
        }
        task.setChaptersRead(task.getChaptersRead() + 1);
    }

    // Adds a new, not-yet-done item to the checklist. Throws TaskValidationException if the text is blank.
    public void addChecklistItem(PracticeTask task, String text) {
        if (text == null || text.isBlank()) {
            throw new TaskValidationException("Checklist item text must not be blank");
        }
        List<ChecklistItem> checklist = new ArrayList<>(task.getChecklist());
        checklist.add(new ChecklistItem(text.trim(), false));
        task.setChecklist(checklist);
    }

    // Marks the checklist item at the given index as done. Throws IndexOutOfBoundsException if there is no item at this index.
    public void completeChecklistItem(PracticeTask task, int index) {
        List<ChecklistItem> checklist = new ArrayList<>(task.getChecklist());
        Objects.checkIndex(index, checklist.size());
        ChecklistItem item = checklist.get(index);
        checklist.set(index, new ChecklistItem(item.text(), true));
        task.setChecklist(checklist);
    }
}
