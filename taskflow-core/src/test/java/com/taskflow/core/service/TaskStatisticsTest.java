package com.taskflow.core.service;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.ProjectTask;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.StudyTask;
import com.taskflow.core.model.Tag;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.service.progress.TaskProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskStatisticsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 19);
    private static final double DELTA = 1e-9;
    private static final Skill SPRING = new Skill(2L, "Spring Boot");

    private final TaskProgressService progressService = new TaskProgressService();
    private final TaskStatistics statistics = new TaskStatistics(progressService, new DeadlineService());

    private StudyTask book;          // Java, 1 of 4 chapters read -> 0.25
    private PracticeTask practice;   // Java, 1 of 2 items done -> 0.5
    private ProjectTask restApi;     // Spring, TODO -> 0.0
    private ProjectTask jpa;         // Spring, DONE -> 1.0
    private List<BaseTask> tasks;

    @BeforeEach
    void setUp() {
        book = TestData.studyTask(1L, 4);
        progressService.readChapter(book);
        book.setDueDate(TODAY.minusDays(3));
        book.setTags(Set.of(new Tag("java"), new Tag("book")));

        practice = TestData.practiceTask(2L);
        progressService.addChecklistItem(practice, "Write code");
        progressService.addChecklistItem(practice, "Write tests");
        progressService.completeChecklistItem(practice, 0);
        practice.setStatus(Status.IN_PROGRESS);
        practice.setDueDate(TODAY.minusDays(1));
        practice.setTags(Set.of(new Tag("java")));

        restApi = new ProjectTask(3L, "REST API", SPRING, Priority.HIGH, "TF-12", 3);
        restApi.setDueDate(TODAY.plusDays(5));
        restApi.setTags(Set.of(new Tag("spring"), new Tag("java")));

        jpa = new ProjectTask(4L, "JPA entities", SPRING, Priority.MEDIUM, "TF-11", 2);
        jpa.setStatus(Status.DONE);
        jpa.setDueDate(TODAY.minusDays(10));

        tasks = List.of(book, practice, restApi, jpa);
    }

    @Test
    void countByStatus_countsOnlyPresentStatuses() {
        Map<Status, Long> counts = statistics.countByStatus(tasks);

        assertEquals(Map.of(Status.TODO, 2L, Status.IN_PROGRESS, 1L, Status.DONE, 1L), counts);
    }

    @Test
    void averageProgressBySkill_averagesPerSkill() {
        Map<Skill, Double> progress = statistics.averageProgressBySkill(tasks);

        assertAll(
                () -> assertEquals(0.375, progress.get(TestData.JAVA), DELTA),   // (0.25 + 0.5) / 2
                () -> assertEquals(0.5, progress.get(SPRING), DELTA)             // (0.0 + 1.0) / 2
        );
    }

    @Test
    void overallProgress_averageOfAllTasks() {
        assertEquals(0.4375, statistics.overallProgress(tasks), DELTA);   // (0.25 + 0.5 + 0 + 1) / 4
        assertEquals(0.0, statistics.overallProgress(List.of()), DELTA);
    }

    @Test
    void overdue_excludesDoneAndFutureTasks_sortedByDueDate() {
        assertEquals(List.of(book, practice), statistics.overdue(tasks, TODAY));
    }

    @Test
    void totalRemainingHours_sumsAllTasks() {
        // book: 3 chapters * 1 h, practice: 1 item * 2 h, restApi: 3 SP * 3 h, jpa: done
        assertEquals(3 + 2 + 9 + 0, statistics.totalRemainingHours(tasks));
    }

    @Test
    void titlesByType_groupsTitles() {
        Map<TaskType, List<String>> titles = statistics.titlesByType(tasks);

        assertEquals(List.of("Read Clean Code"), titles.get(TaskType.STUDY));
        assertEquals(List.of("REST API", "JPA entities"), titles.get(TaskType.PROJECT));
    }

    @Test
    void topTags_mostFrequentFirst_tiesByName() {
        List<Tag> top = statistics.topTags(tasks, 2);

        assertEquals(List.of(new Tag("java"), new Tag("book")), top);
    }

    @Test
    void weakestSkill_returnsLowestProgress() {
        assertEquals(TestData.JAVA, statistics.weakestSkill(tasks).orElseThrow());
        assertTrue(statistics.weakestSkill(List.of()).isEmpty());
    }
}
