package com.taskflow.repository;

import com.taskflow.entity.ChecklistItemEntity;
import com.taskflow.entity.SkillEntity;
import com.taskflow.entity.TagEntity;
import com.taskflow.entity.TaskEntity;
import com.taskflow.model.Status;
import com.taskflow.model.TaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Runs against H2 with the real Flyway migrations, so it also checks that entities match the schema.
// Every test runs in a transaction that is rolled back at the end.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TaskRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SkillRepository skillRepository;

    private SkillEntity java;
    private TagEntity tagJava;
    private TagEntity tagTests;

    @BeforeEach
    void setUp() {
        java = em.persist(new SkillEntity("Java Core", "Collections, streams"));
        tagJava = em.persist(new TagEntity("java"));
        tagTests = em.persist(new TagEntity("tests"));
    }

    private TaskEntity saveTask(String title, Status status) {
        TaskEntity task = new TaskEntity(title, TaskType.PRACTICE, java);
        task.setStatus(status);
        return em.persist(task);
    }

    @Test
    void save_taskWithTagsAndChecklist_reloadsRelations() {
        TaskEntity task = new TaskEntity("Repository", TaskType.PRACTICE, java);
        task.setTags(Set.of(tagJava, tagTests));
        task.addChecklistItem("Interface");
        task.addChecklistItem("Implementation");
        Long id = taskRepository.save(task).getId();
        em.flush();
        em.clear();   // forget cached objects, so the next read really goes to the database

        TaskEntity loaded = taskRepository.findById(id).orElseThrow();

        assertEquals("Java Core", loaded.getSkill().getName());
        assertEquals(2, loaded.getTags().size());
        assertEquals(List.of("Interface", "Implementation"),
                loaded.getChecklist().stream().map(ChecklistItemEntity::getContent).toList());
        assertNotNull(loaded.getCreatedAt());
        assertEquals(0L, loaded.getVersion());
    }

    @Test
    void removeChecklistItem_deletesOrphanRow() {
        TaskEntity task = new TaskEntity("Repository", TaskType.PRACTICE, java);
        ChecklistItemEntity first = task.addChecklistItem("First");
        task.addChecklistItem("Second");
        em.persist(task);
        em.flush();

        task.removeChecklistItem(first);
        em.flush();

        Long count = em.getEntityManager()
                .createQuery("select count(c) from ChecklistItemEntity c", Long.class)
                .getSingleResult();
        assertEquals(1L, count);
    }

    @Test
    void deleteTask_cascadesToChecklistButKeepsTags() {
        TaskEntity task = new TaskEntity("Repository", TaskType.PRACTICE, java);
        task.setTags(Set.of(tagJava));
        task.addChecklistItem("Step");
        em.persist(task);
        em.flush();

        taskRepository.delete(task);
        em.flush();

        Long items = em.getEntityManager()
                .createQuery("select count(c) from ChecklistItemEntity c", Long.class)
                .getSingleResult();
        assertEquals(0L, items);
        assertNotNull(em.find(TagEntity.class, tagJava.getId()));
    }

    @Test
    void duplicateSkillName_violatesUniqueConstraint() {
        assertThrows(DataIntegrityViolationException.class,
                () -> skillRepository.saveAndFlush(new SkillEntity("Java Core", null)));
    }

    @Test
    void deleteSkillWithTasks_violatesForeignKey() {
        saveTask("Generics", Status.TODO);
        em.flush();
        em.clear();

        assertThrows(DataIntegrityViolationException.class, () -> {
            skillRepository.deleteById(java.getId());
            skillRepository.flush();
        });
    }

    @Test
    void derivedQueries_filterByStatusSkillAndTag() {
        TaskEntity todo = saveTask("Generics", Status.TODO);
        TaskEntity done = saveTask("Streams", Status.DONE);
        done.setTags(Set.of(tagJava));
        em.flush();

        assertEquals(List.of(todo), taskRepository.findByStatus(Status.TODO));
        assertEquals(2, taskRepository.findBySkillId(java.getId()).size());
        assertEquals(List.of(done), taskRepository.findByStatusAndSkillId(Status.DONE, java.getId()));
        assertEquals(List.of(done), taskRepository.findByTagsName("java"));
        assertTrue(taskRepository.existsBySkillId(java.getId()));
    }

    @Test
    void findByDueDateBeforeAndStatusNot_returnsOverdueTasks() {
        LocalDate today = LocalDate.of(2026, 10, 19);
        TaskEntity overdue = saveTask("Overdue", Status.IN_PROGRESS);
        overdue.setDueDate(today.minusDays(1));
        TaskEntity doneLate = saveTask("Done late", Status.DONE);
        doneLate.setDueDate(today.minusDays(5));
        TaskEntity future = saveTask("Future", Status.TODO);
        future.setDueDate(today.plusDays(3));
        em.flush();

        assertEquals(List.of(overdue), taskRepository.findByDueDateBeforeAndStatusNot(today, Status.DONE));
    }

    @Test
    void countOverdue_nativeQuery() {
        TaskEntity overdue = saveTask("Overdue", Status.IN_PROGRESS);
        overdue.setDueDate(LocalDate.now().minusDays(1));
        TaskEntity doneLate = saveTask("Done late", Status.DONE);
        doneLate.setDueDate(LocalDate.now().minusDays(5));
        em.flush();

        assertEquals(1L, taskRepository.countOverdue());
    }
}
