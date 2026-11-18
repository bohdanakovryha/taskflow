package com.taskflow.validation;

import com.taskflow.TestData;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.ChecklistItem;
import com.taskflow.model.PracticeTask;
import com.taskflow.model.Priority;
import com.taskflow.model.Skill;
import com.taskflow.model.StudyTask;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskValidatorTest {

    private final TaskValidator validator = new TaskValidator();

    @Test
    void validate_validTasks_passes() {
        assertAll(
                () -> validator.validate(TestData.studyTask(1L, 3)),
                () -> validator.validate(TestData.practiceTask(2L)),
                () -> validator.validate(TestData.projectTask(3L, 5))
        );
    }

    @Test
    void validate_blankTitle_throws() {
        PracticeTask task = new PracticeTask(1L, "  ", TestData.JAVA, Priority.LOW);

        assertThrows(TaskValidationException.class, () -> validator.validate(task));
    }

    @Test
    void validate_tooLongTitle_throws() {
        String title = "x".repeat(TaskValidator.MAX_TITLE_LENGTH + 1);
        PracticeTask task = new PracticeTask(1L, title, TestData.JAVA, Priority.LOW);

        assertThrows(TaskValidationException.class, () -> validator.validate(task));
    }

    @Test
    void validate_blankSkillName_throws() {
        PracticeTask task = new PracticeTask(1L, "Title", new Skill(9L, " "), Priority.LOW);

        assertThrows(TaskValidationException.class, () -> validator.validate(task));
    }

    @Test
    void validate_studyTaskWithoutChapters_throws() {
        assertThrows(TaskValidationException.class, () -> validator.validate(TestData.studyTask(1L, 0)));
    }

    @Test
    void validate_studyTaskReadMoreThanTotal_throws() {
        StudyTask task = TestData.studyTask(1L, 2);
        task.setChaptersRead(3);

        assertThrows(TaskValidationException.class, () -> validator.validate(task));
    }

    @Test
    void validate_practiceTaskWithBlankItem_throws() {
        PracticeTask task = TestData.practiceTask(1L);
        task.setChecklist(List.of(new ChecklistItem(" ", false)));

        assertThrows(TaskValidationException.class, () -> validator.validate(task));
    }

}
