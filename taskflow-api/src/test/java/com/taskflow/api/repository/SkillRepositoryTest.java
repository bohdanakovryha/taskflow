package com.taskflow.api.repository;

import com.taskflow.api.dto.SkillProgressResponse;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.entity.TaskEntity;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.TaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SkillRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private TaskRepository taskRepository;

    private SkillEntity java;
    private SkillEntity spring;

    @BeforeEach
    void setUp() {
        java = em.persist(new SkillEntity("Java Core", null));
        spring = em.persist(new SkillEntity("Spring Boot", null));
        em.persist(new SkillEntity("Algorithms", null));   // a skill without tasks
        task(java, Status.DONE, null);
        task(java, Status.DONE, null);
        task(java, Status.IN_PROGRESS, LocalDate.now().minusDays(1));   // overdue
        task(spring, Status.TODO, LocalDate.now().plusDays(3));
        em.flush();
    }

    private void task(SkillEntity skill, Status status, LocalDate dueDate) {
        TaskEntity task = new TaskEntity("Task", TaskType.PROJECT, skill);
        task.setStatus(status);
        task.setDueDate(dueDate);
        em.persist(task);
    }

    @Test
    void findProgressForAllSkills_countsTasksPerSkill() {
        List<SkillProgressResponse> progress = skillRepository.findProgressForAllSkills();

        assertEquals(List.of("Algorithms", "Java Core", "Spring Boot"),
                progress.stream().map(SkillProgressResponse::skillName).toList());

        SkillProgressResponse algorithms = progress.get(0);
        assertEquals(0L, algorithms.totalTasks());
        assertEquals(0, algorithms.percent());

        SkillProgressResponse javaProgress = progress.get(1);
        assertEquals(3L, javaProgress.totalTasks());
        assertEquals(2L, javaProgress.doneTasks());
        assertEquals(66, javaProgress.percent());
    }

    @Test
    void findProgressForSkill_singleSkillOrEmpty() {
        SkillProgressResponse springProgress = skillRepository.findProgressForSkill(spring.getId()).orElseThrow();

        assertEquals(1L, springProgress.totalTasks());
        assertEquals(0L, springProgress.doneTasks());
        assertTrue(skillRepository.findProgressForSkill(999L).isEmpty());
    }

    @Test
    void countOverdue_nativeQuery() {
        assertEquals(1L, taskRepository.countOverdue());
    }
}
