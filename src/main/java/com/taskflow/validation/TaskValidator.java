package com.taskflow.validation;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.BaseTask;
import com.taskflow.model.ChecklistItem;
import com.taskflow.model.PracticeTask;
import com.taskflow.model.ProjectTask;
import com.taskflow.model.Skill;
import com.taskflow.model.StudyTask;

/**
 * Checks the business rules for skills and tasks before we save them.
 */
public class TaskValidator {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_SKILL_NAME_LENGTH = 100;

    // Checks the common fields plus the fields specific to the task type. Throws TaskValidationException if a rule is broken.
    public void validate(BaseTask task) {
        validateTitle(task.getTitle());
        validateSkill(task.getSkill());

        switch (task) {
            case StudyTask study -> validateStudyTask(study);
            case PracticeTask practice -> validatePracticeTask(practice);
            case ProjectTask ignored -> {
                // No extra rules: a project task's own field (story points) is only required to be positive, which TaskSpecification.Builder already checks.
            }
            default -> throw new IllegalStateException("Unknown task type: " + task.getClass());
        }
    }

    public void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("Task title must not be blank");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new TaskValidationException("Task title must be at most " + MAX_TITLE_LENGTH + " characters");
        }
    }

    public void validateSkill(Skill skill) {
        if (skill == null) {
            throw new TaskValidationException("Skill must not be null");
        }
        String name = skill.getName();
        if (name == null || name.isBlank()) {
            throw new TaskValidationException("Skill name must not be blank");
        }
        if (name.length() > MAX_SKILL_NAME_LENGTH) {
            throw new TaskValidationException("Skill name must be at most " + MAX_SKILL_NAME_LENGTH + " characters");
        }
    }

    private void validateStudyTask(StudyTask task) {
        if (task.getTotalChapters() <= 0) {
            throw new TaskValidationException("Total chapters must be positive");
        }
        if (task.getChaptersRead() < 0 || task.getChaptersRead() > task.getTotalChapters()) {
            throw new TaskValidationException(
                    "Chapters read must be between 0 and " + task.getTotalChapters());
        }
    }

    private void validatePracticeTask(PracticeTask task) {
        for (ChecklistItem item : task.getChecklist()) {
            if (item.text() == null || item.text().isBlank()) {
                throw new TaskValidationException("Checklist item text must not be blank");
            }
        }
    }
}
