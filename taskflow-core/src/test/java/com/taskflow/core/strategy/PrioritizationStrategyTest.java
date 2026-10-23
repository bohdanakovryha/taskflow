package com.taskflow.core.strategy;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Skill;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrioritizationStrategyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 19);
    private static final Skill SPRING = new Skill(2L, "Spring Boot");

    private final BaseTask urgentLow = task(1L, TestData.JAVA, TODAY, Priority.LOW);
    private final BaseTask laterCritical = task(2L, SPRING, TODAY.plusDays(7), Priority.CRITICAL);

    private static BaseTask task(long id, Skill skill, LocalDate due, Priority priority) {
        BaseTask task = new PracticeTask(id, "Task " + id, skill, priority);
        task.setDueDate(due);
        return task;
    }

    private static List<BaseTask> sort(List<BaseTask> tasks, PrioritizationStrategy strategy) {
        List<BaseTask> copy = new ArrayList<>(tasks);
        copy.sort(strategy.comparator());
        return copy;
    }

    @Test
    void deadlineFirst_putsEarliestDeadlineFirst() {
        assertEquals(List.of(urgentLow, laterCritical),
                sort(List.of(laterCritical, urgentLow), new DeadlineFirstStrategy()));
    }

    @Test
    void priorityFirst_putsHighestPriorityFirst() {
        assertEquals(List.of(laterCritical, urgentLow),
                sort(List.of(urgentLow, laterCritical), new PriorityFirstStrategy()));
    }

    @Test
    void weakestSkillFirst_putsLowestProgressSkillFirst() {
        PrioritizationStrategy strategy = new WeakestSkillFirstStrategy(Map.of(TestData.JAVA, 0.9, SPRING, 0.1));

        assertEquals(List.of(laterCritical, urgentLow), sort(List.of(urgentLow, laterCritical), strategy));
    }

    @Test
    void names_areUnique() {
        assertEquals(List.of("deadline", "priority", "weakest-skill"), List.of(
                new DeadlineFirstStrategy().name(),
                new PriorityFirstStrategy().name(),
                new WeakestSkillFirstStrategy(Map.of()).name()));
    }
}
