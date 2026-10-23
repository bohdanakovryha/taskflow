package com.taskflow.core.factory;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.ChecklistItem;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.ProjectTask;
import com.taskflow.core.model.StudyTask;
import com.taskflow.core.model.Tag;
import com.taskflow.core.service.TaskTagService;
import com.taskflow.core.validation.TaskValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongSupplier;

// Creates the right BaseTask subclass for a TaskSpec, so callers don't need to know
// which subclass to instantiate or how to fill it in.
public class TaskFactory {

    private final LongSupplier idSupplier;
    private final TaskTagService tagService;
    private final TaskValidator validator;

    public TaskFactory(LongSupplier idSupplier, TaskTagService tagService, TaskValidator validator) {
        this.idSupplier = Objects.requireNonNull(idSupplier, "idSupplier must not be null");
        this.tagService = Objects.requireNonNull(tagService, "tagService must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    // Creates and validates a new task.
    // Throws TaskValidationException if the result breaks a business rule.
    public BaseTask create(TaskSpec spec) {
        Objects.requireNonNull(spec, "spec must not be null");
        long id = idSupplier.getAsLong();

        BaseTask task = switch (spec.getType()) {
            case STUDY -> createStudyTask(id, spec);
            case PRACTICE -> createPracticeTask(id, spec);
            case PROJECT -> new ProjectTask(id, spec.getTitle(), spec.getSkill(), spec.getPriority(),
                    spec.getJiraKey(), spec.getStoryPoints());
        };

        task.setDescription(spec.getDescription());
        task.setDueDate(spec.getDueDate());

        Set<Tag> tags = new HashSet<>();
        for (String tagName : spec.getTags()) {
            tags.add(tagService.createTag(tagName));
        }
        task.setTags(tags);

        validator.validate(task);
        return task;
    }

    private StudyTask createStudyTask(long id, TaskSpec spec) {
        StudyTask task = new StudyTask(id, spec.getTitle(), spec.getSkill(), spec.getPriority(),
                spec.getTotalChapters());
        task.setSource(spec.getSource());
        return task;
    }

    private PracticeTask createPracticeTask(long id, TaskSpec spec) {
        PracticeTask task = new PracticeTask(id, spec.getTitle(), spec.getSkill(), spec.getPriority());

        List<ChecklistItem> checklist = new ArrayList<>();
        for (String text : spec.getChecklist()) {
            checklist.add(new ChecklistItem(text, false));
        }
        task.setChecklist(checklist);

        return task;
    }
}
