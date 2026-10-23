package com.taskflow.core.factory;

import com.taskflow.core.TestData;
import com.taskflow.core.exception.TaskValidationException;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.TaskType;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskSpecTest {

    @Test
    void builder_appliesDefaults() {
        TaskSpec spec = TaskSpec.builder(TaskType.PRACTICE, "Write tests", TestData.JAVA).build();

        assertAll(
                () -> assertEquals(Priority.MEDIUM, spec.getPriority()),
                () -> assertEquals("", spec.getDescription()),
                () -> assertNull(spec.getDueDate()),
                () -> assertEquals(Set.of(), spec.getTags())
        );
    }

    @Test
    void builder_setsOptionalFields() {
        TaskSpec spec = TaskSpec.builder(TaskType.STUDY, "Clean Code", TestData.JAVA)
                .priority(Priority.HIGH)
                .tag("book")
                .tag("book")
                .chapters(3)
                .source("Robert C. Martin")
                .build();

        assertEquals(Priority.HIGH, spec.getPriority());
        assertEquals(Set.of("book"), spec.getTags());
        assertEquals(3, spec.getTotalChapters());
    }

    @Test
    void build_studyWithoutChapters_throws() {
        TaskSpec.Builder builder = TaskSpec.builder(TaskType.STUDY, "Docs", TestData.JAVA);

        assertThrows(TaskValidationException.class, builder::build);
    }

    @Test
    void build_projectWithoutJira_throws() {
        TaskSpec.Builder builder = TaskSpec.builder(TaskType.PROJECT, "REST", TestData.JAVA);

        assertThrows(TaskValidationException.class, builder::build);
    }

    @Test
    void getTags_isReadOnly() {
        TaskSpec spec = TaskSpec.builder(TaskType.PRACTICE, "Task", TestData.JAVA).tag("java").build();

        assertThrows(UnsupportedOperationException.class, () -> spec.getTags().add("hack"));
    }
}
