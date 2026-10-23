package com.taskflow.core.service;

import com.taskflow.core.TestData;
import com.taskflow.core.exception.DuplicateTaskException;
import com.taskflow.core.exception.TaskNotFoundException;
import com.taskflow.core.exception.TaskValidationException;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.StudyTask;
import com.taskflow.core.model.Tag;
import com.taskflow.core.repository.InMemoryRepository;
import com.taskflow.core.validation.TaskValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new InMemoryRepository<>(), new TaskValidator());
    }

    @Test
    void create_thenGetById_returnsTask() {
        BaseTask task = service.create(TestData.practiceTask(1L));

        assertEquals(task, service.getById(1L));
    }

    @Test
    void create_duplicateId_throws() {
        service.create(TestData.practiceTask(1L));

        assertThrows(DuplicateTaskException.class, () -> service.create(TestData.studyTask(1L, 3)));
    }

    @Test
    void create_invalidTask_throwsAndDoesNotSave() {
        PracticeTask invalid = new PracticeTask(1L, " ", TestData.JAVA, Priority.LOW);

        assertThrows(TaskValidationException.class, () -> service.create(invalid));
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void getById_missing_throwsWithMessage() {
        TaskNotFoundException ex = assertThrows(TaskNotFoundException.class, () -> service.getById(42L));

        assertEquals("Task with id 42 not found", ex.getMessage());
        assertEquals(42L, ex.getTaskId());
    }

    @Test
    void findBySkillStatusAndTag_filterTasks() {
        Skill spring = new Skill(2L, "Spring Boot");
        BaseTask javaTask = service.create(TestData.practiceTask(1L));
        BaseTask springTask = service.create(new PracticeTask(2L, "REST API", spring, Priority.HIGH));
        springTask.setStatus(Status.IN_PROGRESS);
        springTask.setTags(Set.of(new Tag("rest")));

        assertEquals(List.of(javaTask), service.findBySkill(TestData.JAVA));
        assertEquals(List.of(springTask), service.findByStatus(Status.IN_PROGRESS));
        assertEquals(List.of(springTask), service.findByTag(new Tag("rest")));
    }

    @Test
    void findByType_returnsTypedList() {
        service.create(TestData.practiceTask(1L));
        service.create(TestData.studyTask(2L, 5));

        List<StudyTask> studyTasks = service.findByType(StudyTask.class);

        assertEquals(1, studyTasks.size());
        assertEquals(5, studyTasks.get(0).getTotalChapters());
    }

    @Test
    void update_existingTask_savesChanges() {
        BaseTask task = service.create(TestData.practiceTask(1L));
        task.setTitle("Updated title");

        service.update(task);

        assertEquals("Updated title", service.getById(1L).getTitle());
    }

    @Test
    void update_missingTask_throws() {
        assertThrows(TaskNotFoundException.class, () -> service.update(TestData.practiceTask(99L)));
    }

    @Test
    void delete_existingAndMissing() {
        service.create(TestData.practiceTask(1L));

        service.delete(1L);

        assertTrue(service.findAll().isEmpty());
        assertThrows(TaskNotFoundException.class, () -> service.delete(1L));
    }
}
