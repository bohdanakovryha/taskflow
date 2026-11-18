package com.taskflow.factory;

import com.taskflow.model.BaseTask;
import com.taskflow.model.ChecklistItem;
import com.taskflow.model.PracticeTask;
import com.taskflow.model.ProjectTask;
import com.taskflow.model.StudyTask;
import com.taskflow.model.Tag;
import com.taskflow.service.TaskTagService;
import com.taskflow.validation.TaskValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongSupplier;

/**
 * Creates the right BaseTask subclass for a TaskSpecification, so callers don't need to know
 * which subclass to instantiate or how to fill it in.
 */
public class TaskFactory {

    private final LongSupplier idSupplier;
    private final TaskTagService tagService;
    private final TaskValidator validator;

    public TaskFactory(LongSupplier idSupplier, TaskTagService tagService, TaskValidator validator) {
        this.idSupplier = Objects.requireNonNull(idSupplier, "idSupplier must not be null");
        this.tagService = Objects.requireNonNull(tagService, "tagService must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    // Creates and validates a new task. Throws TaskValidationException if the result breaks a business rule.
    public BaseTask create(TaskSpecification specification) {
        Objects.requireNonNull(specification, "specification must not be null");
        long id = idSupplier.getAsLong();

        BaseTask task = switch (specification.getType()) {
            case STUDY -> createStudyTask(id, specification);
            case PRACTICE -> createPracticeTask(id, specification);
            case PROJECT -> new ProjectTask(id, specification.getTitle(), specification.getSkill(),
                    specification.getPriority(), specification.getStoryPoints());
        };

        task.setDescription(specification.getDescription());
        task.setDueDate(specification.getDueDate());

        Set<Tag> tags = new HashSet<>();
        for (String tagName : specification.getTags()) {
            tags.add(tagService.createTag(tagName));
        }
        task.setTags(tags);

        validator.validate(task);
        return task;
    }

    private StudyTask createStudyTask(long id, TaskSpecification specification) {
        StudyTask task = new StudyTask(id, specification.getTitle(), specification.getSkill(),
                specification.getPriority(), specification.getTotalChapters());
        task.setSource(specification.getSource());
        return task;
    }

    private PracticeTask createPracticeTask(long id, TaskSpecification specification) {
        PracticeTask task = new PracticeTask(id, specification.getTitle(), specification.getSkill(),
                specification.getPriority());

        List<ChecklistItem> checklist = new ArrayList<>();
        for (String text : specification.getChecklist()) {
            checklist.add(new ChecklistItem(text, false));
        }
        task.setChecklist(checklist);

        return task;
    }
}
