package com.taskflow.core.factory;

import com.taskflow.core.TestData;
import com.taskflow.core.exception.TaskValidationException;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.ProjectTask;
import com.taskflow.core.model.StudyTask;
import com.taskflow.core.model.Tag;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.service.TaskTagService;
import com.taskflow.core.validation.TaskValidator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFactoryTest {

    private final AtomicLong ids = new AtomicLong(100);
    private final TaskFactory factory =
            new TaskFactory(ids::incrementAndGet, new TaskTagService(), new TaskValidator());

    @Test
    void create_study_returnsStudyTask() {
        BaseTask task = factory.create(TaskSpec.builder(TaskType.STUDY, "Head First", TestData.JAVA)
                .chapters(5)
                .source("Head First Design Patterns")
                .dueDate(LocalDate.of(2026, 10, 25))
                .tag(" Patterns ")
                .build());

        assertTrue(task instanceof StudyTask);
        StudyTask study = (StudyTask) task;
        assertEquals(101L, study.getId());
        assertEquals(5, study.getTotalChapters());
        assertEquals("Head First Design Patterns", study.getSource());
        assertEquals(Set.of(new Tag("patterns")), study.getTags());
    }

    @Test
    void create_practice_copiesChecklist() {
        BaseTask task = factory.create(TaskSpec.builder(TaskType.PRACTICE, "Repository", TestData.JAVA)
                .checklistItem("Interface")
                .checklistItem("Implementation")
                .build());

        assertTrue(task instanceof PracticeTask);
        assertEquals(2, ((PracticeTask) task).getChecklist().size());
    }

    @Test
    void create_project_setsJiraFields() {
        BaseTask task = factory.create(TaskSpec.builder(TaskType.PROJECT, "Builder", TestData.JAVA)
                .jira("TF-7", 3)
                .build());

        assertTrue(task instanceof ProjectTask);
        assertEquals("TF-7", ((ProjectTask) task).getJiraKey());
        assertEquals(TaskType.PROJECT, task.getType());
    }

    @Test
    void create_usesIdSupplierForEveryTask() {
        TaskSpec spec = TaskSpec.builder(TaskType.PRACTICE, "Task", TestData.JAVA).build();

        assertEquals(101L, factory.create(spec).getId());
        assertEquals(102L, factory.create(spec).getId());
    }

    @Test
    void create_invalidResult_throws() {
        TaskSpec spec = TaskSpec.builder(TaskType.PROJECT, "Bad key", TestData.JAVA)
                .jira("tf-7", 3)
                .build();

        assertThrows(TaskValidationException.class, () -> factory.create(spec));
    }
}
